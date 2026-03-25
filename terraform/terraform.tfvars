aws_region     = "us-east-1"
environment    = "dev"
project_name   = "ims-app"
instance_type  = "t3.medium"
instance_count = 1
key_pair_name  = "your-key-pair-name"

# Update this to your EC2 SSH key pair name
# allowed_ssh_cidr = ["YOUR_IP/32"]  # Restrict to your IP for better security

tags = {
  Owner       = "DevOps Team"
  CostCenter  = "Engineering"
  Application = "Incident Management System"
}
