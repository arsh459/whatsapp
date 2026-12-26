variable "domain" {
  description = "Domain or subdomain that serves the app, without https://"
  type        = string

  validation {
    condition     = can(regex("^[a-z0-9-]+(\\.[a-z0-9-]+)+$", var.domain))
    error_message = "Use a bare domain such as chat.example.com."
  }
}

variable "region" {
  description = "AWS region"
  type        = string
  default     = "ap-south-1"
}

variable "instance_type" {
  description = "EC2 instance type, must be ARM"
  type        = string
  default     = "t4g.small"
}

variable "repository_url" {
  description = "Public Git repository to deploy"
  type        = string
  default     = "https://github.com/arsh459/whatsapp.git"
}

variable "branch" {
  description = "Git branch to deploy"
  type        = string
  default     = "main"
}
