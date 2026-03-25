variable "aws_region" {
  type        = string
  default     = "us-east-1"
  description = "AWS region for resources"
}

variable "environment" {
  type        = string
  default     = "dev"
  description = "Environment name (dev, staging, prod)"
}

variable "project_name" {
  type        = string
  default     = "ims-app"
  description = "Project name for resource naming"
}

variable "instance_type" {
  type        = string
  default     = "t3.medium"
  description = "EC2 instance type"
}

variable "instance_count" {
  type        = number
  default     = 1
  description = "Number of EC2 instances to create"
}

variable "root_volume_size" {
  type        = number
  default     = 30
  description = "Root volume size in GB"
}

variable "root_volume_type" {
  type        = string
  default     = "gp3"
  description = "Root volume type"
}

variable "enable_public_ip" {
  type        = bool
  default     = true
  description = "Enable public IP assignment"
}

variable "key_pair_name" {
  type        = string
  description = "EC2 key pair name for SSH access"
}

variable "allowed_ssh_cidr" {
  type        = list(string)
  default     = ["0.0.0.0/0"]
  description = "CIDR blocks allowed for SSH access"
}

variable "tags" {
  type        = map(string)
  default     = {}
  description = "Additional tags for resources"
}
