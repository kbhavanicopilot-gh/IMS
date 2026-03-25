# Security Group for EC2 instance
resource "aws_security_group" "ims_app_sg" {
  name        = "${var.project_name}-sg"
  description = "Security group for IMS Spring Boot application"

  # Allow SSH
  ingress {
    from_port   = 22
    to_port     = 22
    protocol    = "tcp"
    cidr_blocks = var.allowed_ssh_cidr
  }

  # Allow HTTP
  ingress {
    from_port   = 80
    to_port     = 80
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  # Allow HTTPS
  ingress {
    from_port   = 443
    to_port     = 443
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  # Allow Spring Boot application port
  ingress {
    from_port   = 8080
    to_port     = 8080
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  # Allow all outbound traffic
  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = merge(var.tags, {
    Name = "${var.project_name}-sg"
  })
}

# Network Interface
resource "aws_network_interface" "ims_app_eni" {
  count           = var.instance_count
  security_groups = [aws_security_group.ims_app_sg.id]

  tags = merge(var.tags, {
    Name = "${var.project_name}-eni-${count.index + 1}"
  })
}

# EC2 Instance
resource "aws_instance" "ims_app" {
  count                = var.instance_count
  ami                  = data.aws_ami.ubuntu.id
  instance_type        = var.instance_type
  key_name             = var.key_pair_name
  iam_instance_profile = aws_iam_instance_profile.ims_app_profile.name

  network_interface {
    network_interface_id = aws_network_interface.ims_app_eni[count.index].id
    device_index         = 0
  }

  associate_public_ip_address = var.enable_public_ip

  # Root volume configuration
  root_block_device {
    volume_type           = var.root_volume_type
    volume_size           = var.root_volume_size
    delete_on_termination = true
    encrypted             = true

    tags = merge(var.tags, {
      Name = "${var.project_name}-root-vol-${count.index + 1}"
    })
  }

  # User data script to install Docker and pull the image
  user_data = base64encode(templatefile("${path.module}/user_data.sh", {
    docker_image = var.docker_image
  }))

  monitoring = true

  tags = merge(var.tags, {
    Name = "${var.project_name}-instance-${count.index + 1}"
  })

  depends_on = [
    aws_iam_role_policy_attachment.ims_app_ssm_policy
  ]
}

# IAM Role for EC2 instances
resource "aws_iam_role" "ims_app_role" {
  name = "${var.project_name}-role"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Action = "sts:AssumeRole"
        Effect = "Allow"
        Principal = {
          Service = "ec2.amazonaws.com"
        }
      }
    ]
  })

  tags = merge(var.tags, {
    Name = "${var.project_name}-role"
  })
}

# IAM Role Policy for SSM and CloudWatch
resource "aws_iam_role_policy_attachment" "ims_app_ssm_policy" {
  role       = aws_iam_role.ims_app_role.name
  policy_arn = "arn:aws:iam::aws:policy/AmazonSSMManagedInstanceCore"
}

resource "aws_iam_role_policy_attachment" "ims_app_cloudwatch_policy" {
  role       = aws_iam_role.ims_app_role.name
  policy_arn = "arn:aws:iam::aws:policy/CloudWatchAgentServerPolicy"
}

# IAM Instance Profile
resource "aws_iam_instance_profile" "ims_app_profile" {
  name = "${var.project_name}-instance-profile"
  role = aws_iam_role.ims_app_role.name
}

# Elastic IP for persistent public IP
resource "aws_eip" "ims_app_eip" {
  count    = var.enable_public_ip ? var.instance_count : 0
  instance = aws_instance.ims_app[count.index].id
  domain   = "vpc"

  tags = merge(var.tags, {
    Name = "${var.project_name}-eip-${count.index + 1}"
  })

  depends_on = [aws_instance.ims_app]
}

# Data source to get the latest Ubuntu 22.04 AMI
data "aws_ami" "ubuntu" {
  most_recent = true
  owners      = ["099720109477"] # Canonical

  filter {
    name   = "name"
    values = ["ubuntu/images/hvm-ssd/ubuntu-jammy-22.04-amd64-server-*"]
  }

  filter {
    name   = "virtualization-type"
    values = ["hvm"]
  }
}
