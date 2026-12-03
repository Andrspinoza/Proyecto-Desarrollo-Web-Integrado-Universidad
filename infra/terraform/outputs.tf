output "nodes" {
  description = "VPS de Contabo leídas por la API"
  value       = { for id, n in data.contabo_instance.node : id => n.ip_config[0].v4[0].ip }
}

output "k3s_tunnel_id" {
  description = "ID del túnel que corre dentro de K3s"
  value       = cloudflare_zero_trust_tunnel_cloudflared.k3s.id
}

output "k3s_tunnel_token" {
  description = "Token para el secreto tunnel-token del namespace cloudflared"
  value       = data.cloudflare_zero_trust_tunnel_cloudflared_token.k3s.token
  sensitive   = true
}

output "app_target" {
  description = "Destino actual de que-sale.me"
  value       = local.app_target
}
