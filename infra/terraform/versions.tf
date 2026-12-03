terraform {
  required_version = ">= 1.6.0"

  backend "s3" {
    bucket                      = "quesale-tfstate"
    key                         = "quesale/terraform.tfstate"
    region                      = "auto"
    skip_credentials_validation = true
    skip_region_validation      = true
    skip_requesting_account_id  = true
    skip_metadata_api_check     = true
    skip_s3_checksum            = true
    use_path_style              = true
  }

  required_providers {
    contabo = {
      source  = "contabo/contabo"
      version = "0.1.44"
    }
    cloudflare = {
      source  = "cloudflare/cloudflare"
      version = "5.29.0"
    }
    random = {
      source  = "hashicorp/random"
      version = "~> 3.6"
    }
  }
}
