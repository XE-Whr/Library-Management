package org.example.library.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public record BookRequest(

        @NotBlank(message = "书名不能为空")
        @Size(max = 100, message = "书名不能超过100个字符")
        String title,

        @NotBlank(message = "作者不能为空")
        @Size(max = 50, message = "作者不能超过 50 个字符")
        String author,

        @NotBlank(message = "分类不能为空")
        @Pattern(regexp = "技术|文学|科普|旅行", message = "分类只能是：技术、文学、科普、旅行")
        String category,

        @NotNull(message = "库存数量不能为空")
        @Min(value = 0, message = "库存数量必须大于或等于 0")
        @Max(value = 99999, message = "库存数量不能超过 99999")
        Integer stock) {

}
