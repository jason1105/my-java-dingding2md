package com.dingding2md.controller;

import com.dingding2md.model.ConvertResult;
import com.dingding2md.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class WebController {

    private final DocumentService documentService;

    @GetMapping
    public String index() {
        return "index";
    }

    @PostMapping("/convert")
    public String convert(@RequestParam String docUrl,
                          @RequestParam(required = false) String docId,
                          Model model) {
        ConvertResult result = documentService.convertToMarkdown(docUrl, docId);
        model.addAttribute("result", result);
        return "result";
    }
}