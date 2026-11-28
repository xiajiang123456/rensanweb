package com.ninja.hub.dto;

import java.util.List;

public record PageResult<T>(long total, List<T> records) {
}
