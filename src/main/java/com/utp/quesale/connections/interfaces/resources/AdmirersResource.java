package com.utp.quesale.connections.interfaces.resources;

import java.util.List;

public record AdmirersResource(int count, boolean unlocked, List<String> teaserUrls, List<AdmirerResource> admirers) {
}
