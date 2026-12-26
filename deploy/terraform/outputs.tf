output "dns_record" {
  description = "DNS record to add at your domain provider"
  value       = "${var.domain}  A  ${aws_eip.server.public_ip}"
}

output "url" {
  value = "https://${var.domain}"
}

output "server_shell" {
  description = "Opens a shell on the server in the browser"
  value       = "https://${var.region}.console.aws.amazon.com/systems-manager/session-manager/${aws_instance.server.id}?region=${var.region}"
}
