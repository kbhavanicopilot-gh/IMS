# IMS App Terraform Configuration

This directory contains Terraform configuration for deploying the IMS Spring Boot application on AWS EC2.

## Prerequisites

1. Install Terraform (>= 1.0)
2. Install AWS CLI and configure credentials
3. Create an EC2 Key Pair in AWS

## Files

- `provider.tf` - AWS provider configuration
- `variables.tf` - Variable definitions
- `main.tf` - EC2 instance, security group, and IAM resources
- `outputs.tf` - Output values
- `terraform.tfvars` - Variable values (customize this)
- `user_data.sh` - EC2 initialization script
- `backend.tf` - S3 backend configuration (optional)

## Setup

1. Update `terraform.tfvars`:
   ```hcl
   key_pair_name = "your-key-pair-name"
   allowed_ssh_cidr = ["YOUR_IP/32"]  # Replace with your IP
   ```

2. Initialize Terraform:
   ```bash
   terraform init
   ```

3. Review the plan:
   ```bash
   terraform plan
   ```

4. Apply the configuration:
   ```bash
   terraform apply
   ```

## Outputs

After successful deployment, Terraform will output:
- Instance IDs
- Public IP addresses
- SSH command
- Application URL

## Access the Application

SSH into the instance:
```bash
ssh -i /path/to/key.pem ubuntu@<PUBLIC_IP>
```

Access the application:
```
http://<PUBLIC_IP>:8080
```

## Destroy Resources

To delete all resources:
```bash
terraform destroy
```

## Security Best Practices

1. **Restrict SSH**: Update `allowed_ssh_cidr` to your IP
2. **Use Secrets**: Store sensitive values in AWS Secrets Manager
3. **Enable Encryption**: Root volumes are encrypted by default
4. **Network Security**: Enable VPC Flow Logs
5. **Monitoring**: Use CloudWatch for logs and metrics

## Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `aws_region` | us-east-1 | AWS region |
| `instance_type` | t3.medium | EC2 instance type |
| `instance_count` | 1 | Number of instances |
| `key_pair_name` | - | EC2 key pair name (required) |
| `enable_public_ip` | true | Assign public IP |

## Troubleshooting

- **Terraform state lock**: Delete `.terraform` directory and retry
- **AWS credentials**: Check `~/.aws/credentials` and `~/.aws/config`
- **Instance fails to start**: Check user_data logs: `/var/log/user-data.log`
