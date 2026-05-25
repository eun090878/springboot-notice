package com.prac.notice.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FileResult {

    private String originalName;
    private String savedName;
    private String fileLocation;
}