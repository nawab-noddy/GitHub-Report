package com.eagle.githubreport.dto;

public record GithubCollaborator(String login, Permissions permissions) {
    public record Permissions(boolean admin, boolean push, boolean pull) {}
}