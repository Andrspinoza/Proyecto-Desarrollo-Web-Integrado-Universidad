package com.utp.quesale.chatextras.application.dtos;

public record ChatExtraEvent(String type, ChatMediaDto media, ReactionDto reaction) {
    public static ChatExtraEvent ofMedia(ChatMediaDto media) {
        return new ChatExtraEvent("MEDIA", media, null);
    }

    public static ChatExtraEvent ofReaction(ReactionDto reaction) {
        return new ChatExtraEvent("REACTION", null, reaction);
    }
}
