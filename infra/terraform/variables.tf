variable "contabo_client_id" {
  description = "Client ID de la API de Contabo"
  type        = string
  sensitive   = true
}

variable "contabo_client_secret" {
  description = "Client secret de la API de Contabo"
  type        = string
  sensitive   = true
}

variable "contabo_user" {
  description = "Usuario de la API de Contabo"
  type        = string
  sensitive   = true
}

variable "contabo_password" {
  description = "Contraseña del usuario de la API de Contabo"
  type        = string
  sensitive   = true
}

variable "existing_instance_ids" {
  description = "IDs de las VPS en la API de Contabo (con el prefijo 20), en orden de nodo"
  type        = list(string)

  validation {
    condition     = length(var.existing_instance_ids) > 0
    error_message = "Debe haber al menos una VPS."
  }
}

variable "domain" {
  description = "Dominio de la aplicación"
  type        = string
}

variable "cloudflare_api_token" {
  description = "Token de Cloudflare con permiso de editar el DNS de la zona"
  type        = string
  sensitive   = true
}

variable "cloudflare_tunnel_token" {
  description = "Token de Cloudflare con permiso de editar túneles de la cuenta"
  type        = string
  sensitive   = true
}

variable "cloudflare_zone_id" {
  description = "Zone ID del dominio en Cloudflare"
  type        = string
}

variable "cloudflare_account_id" {
  description = "Account ID de Cloudflare"
  type        = string
  default     = "d82d6294d49e155f795b980299b8237b"
}

variable "old_tunnel_id" {
  description = "Túnel que sirve producción desde la VPS 1"
  type        = string
  default     = "5bb4fec6-bf94-41a7-a044-8bf39a99e4fb"
}

variable "production_on_k3s" {
  description = "true apunta que-sale.me al túnel de K3s; false lo deja en la VPS 1"
  type        = bool
  default     = false
}
