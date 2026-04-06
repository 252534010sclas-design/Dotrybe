package com.example.dotrybe.ai;

import java.util.*;

public class LocalLlmEngine {

    public static String generateSeoSuggestions(Map<String, Integer> keywords) {
        StringBuilder sb = new StringBuilder();
        sb.append("AI SEO Analysis (LLM-assisted)\n\n");

        if (keywords.containsKey("seo")) {
            sb.append("• Improve meta title and description\n");
        }
        if (keywords.containsKey("speed")) {
            sb.append("• Optimize page load time\n");
        }
        if (keywords.containsKey("mobile")) {
            sb.append("• Ensure mobile-first design\n");
        }
        if (keywords.containsKey("content")) {
            sb.append("• Increase content depth and relevance\n");
        }

        sb.append("\nGeneral Suggestions:\n");
        sb.append("• Add structured data\n");
        sb.append("• Improve internal linking\n");
        sb.append("• Optimize headings (H1–H3)\n");

        return sb.toString();
    }

    public static String generateCaption(List<String> tokens) {
        String topic = tokens.isEmpty() ? "your brand" : tokens.get(0);
        return "🚀 Boost your online presence with " + topic +
                "! Smart strategies, real growth. #DigitalMarketing";
    }

    public static String generateScript(List<String> tokens) {
        String topic = tokens.isEmpty() ? "Digital Marketing" : tokens.get(0);
        return "Intro: Why " + topic + " matters\n\n" +
                "Body: Benefits and strategies\n\n" +
                "CTA: Start growing today!";
    }
}
