provider "contabo" {
  oauth2_client_id     = var.contabo_client_id
  oauth2_client_secret = var.contabo_client_secret
  oauth2_user          = var.contabo_user
  oauth2_pass          = var.contabo_password
}

provider "cloudflare" {
  api_token = var.cloudflare_api_token
}

provider "cloudflare" {
  alias     = "tunnel"
  api_token = var.cloudflare_tunnel_token
}

locals {
  old_tunnel_cname = "${var.old_tunnel_id}.cfargotunnel.com"
  new_tunnel_cname = "${cloudflare_zero_trust_tunnel_cloudflared.k3s.id}.cfargotunnel.com"
  app_target       = var.production_on_k3s ? local.new_tunnel_cname : local.old_tunnel_cname
}

data "contabo_instance" "node" {
  for_each = toset(var.existing_instance_ids)
  id       = each.value
}

resource "random_bytes" "tunnel_secret" {
  length = 32
}

resource "cloudflare_zero_trust_tunnel_cloudflared" "k3s" {
  provider      = cloudflare.tunnel
  account_id    = var.cloudflare_account_id
  name          = "quesale-k3s"
  config_src    = "cloudflare"
  tunnel_secret = random_bytes.tunnel_secret.base64

  lifecycle {
    prevent_destroy = true
  }
}

resource "cloudflare_zero_trust_tunnel_cloudflared_config" "k3s" {
  provider   = cloudflare.tunnel
  account_id = var.cloudflare_account_id
  tunnel_id  = cloudflare_zero_trust_tunnel_cloudflared.k3s.id

  config = {
    ingress = [
      {
        hostname = "staging.${var.domain}"
        service  = "http://web.quesale-prueba.svc.cluster.local:80"
      },
      {
        hostname = var.domain
        service  = "http://web.quesale.svc.cluster.local:80"
      },
      {
        hostname = "www.${var.domain}"
        service  = "http://web.quesale.svc.cluster.local:80"
      },
      {
        service = "http_status:404"
      },
    ]
  }
}

data "cloudflare_zero_trust_tunnel_cloudflared_token" "k3s" {
  provider   = cloudflare.tunnel
  account_id = var.cloudflare_account_id
  tunnel_id  = cloudflare_zero_trust_tunnel_cloudflared.k3s.id
}

resource "cloudflare_dns_record" "staging" {
  zone_id = var.cloudflare_zone_id
  name    = "staging.${var.domain}"
  type    = "CNAME"
  content = local.new_tunnel_cname
  ttl     = 1
  proxied = true
}

import {
  to = cloudflare_dns_record.app
  id = "${var.cloudflare_zone_id}/eef6f5786f3625f4f2c91f5c1d9455c3"
}

resource "cloudflare_dns_record" "app" {
  zone_id = var.cloudflare_zone_id
  name    = var.domain
  type    = "CNAME"
  content = local.app_target
  ttl     = 1
  proxied = true

  lifecycle {
    prevent_destroy = true
  }
}

import {
  to = cloudflare_dns_record.www
  id = "${var.cloudflare_zone_id}/eb190a1b8512ff760720adc12d8cdbad"
}

resource "cloudflare_dns_record" "www" {
  zone_id = var.cloudflare_zone_id
  name    = "www.${var.domain}"
  type    = "CNAME"
  content = local.app_target
  ttl     = 1
  proxied = true

  lifecycle {
    prevent_destroy = true
  }
}
