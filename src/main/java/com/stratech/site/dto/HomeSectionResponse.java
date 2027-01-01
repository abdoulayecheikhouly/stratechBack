package com.stratech.site.dto;

import java.util.List;

public record HomeSectionResponse(String title, List<HomeCardResponse> cards) {
}
