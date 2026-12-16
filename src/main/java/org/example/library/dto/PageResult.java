package org.example.library.dto;


import java.util.List;

public record  PageResult<T>(List<T> list, Long total, int page, int size) {
}
