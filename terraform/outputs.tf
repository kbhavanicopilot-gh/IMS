output "instance_ids" {
  description = "The IDs of the EC2 instances"
  value       = aws_instance.ims_app[*].id
}

output "instance_public_ips" {
  description = "The public IP addresses of the EC2 instances"
  value       = var.enable_public_ip ? aws_eip.ims_app_eip[*].public_ip : null
}

output "instance_private_ips" {
  description = "The private IP addresses of the EC2 instances"
  value       = aws_instance.ims_app[*].private_ip
}

output "security_group_id" {
  description = "The ID of the security group"
  value       = aws_security_group.ims_app_sg.id
}

output "security_group_name" {
  description = "The name of the security group"
  value       = aws_security_group.ims_app_sg.name
}

output "iam_role_name" {
  description = "The name of the IAM role"
  value       = aws_iam_role.ims_app_role.name
}

output "instance_public_dns" {
  description = "The public DNS names of the EC2 instances"
  value       = aws_instance.ims_app[*].public_dns
}

output "ssh_command" {
  description = "SSH command to connect to the instance"
  value = var.enable_public_ip ? format(
    "ssh -i /path/to/key.pem ubuntu@%s",
    aws_eip.ims_app_eip[0].public_ip
  ) : "Instance does not have a public IP"
}

output "application_url" {
  description = "URL to access the IMS application"
  value = var.enable_public_ip ? format(
    "http://%s:8080",
    aws_eip.ims_app_eip[0].public_ip
  ) : "Instance does not have a public IP"
}
