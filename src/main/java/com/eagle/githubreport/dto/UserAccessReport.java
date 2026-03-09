package com.eagle.githubreport.dto;

import java.util.List;
import java.util.Map;

public record UserAccessReport(
        String organization,
        int totalUsers,
        Map<String, List<RepoAccess>> userAccessMap
) {}