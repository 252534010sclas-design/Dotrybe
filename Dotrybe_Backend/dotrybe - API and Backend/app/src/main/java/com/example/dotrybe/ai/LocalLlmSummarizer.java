package com.example.dotrybe.ai;

import java.util.List;

public class LocalLlmSummarizer {

    // ================= SEO =================
    public static String summarizeSeo(
            String url,
            List<String> issues,
            List<String> suggestions
    ) {
        StringBuilder summary = new StringBuilder();

        summary.append("SEO Summary for ").append(url).append("\n\n");

        if (issues.isEmpty()) {
            summary.append("Your website follows basic SEO practices.\n\n");
        } else {
            summary.append("Your website has ")
                    .append(issues.size())
                    .append(" SEO issues that need attention.\n\n");
        }

        summary.append("Key Observations:\n");
        for (String issue : issues) {
            summary.append("• ").append(issue).append("\n");
        }

        summary.append("\nRecommended Actions:\n");
        for (String s : suggestions) {
            summary.append("• ").append(s).append("\n");
        }

        summary.append("\nOverall, improving these areas will enhance search visibility and user experience.");

        return summary.toString();
    }

    // ================= SCRIPT =================
    public static String generateScript(String topic) {

        if (topic == null || topic.trim().isEmpty()) {
            return "Please enter a valid topic for script generation.";
        }

        return "Video Script for \"" + topic + "\"\n\n"
                + "Introduction:\n"
                + "Welcome to our channel! Today we’ll talk about " + topic + ".\n\n"
                + "Main Content:\n"
                + "• What is " + topic + "\n"
                + "• Why it is important\n"
                + "• How it helps businesses grow\n\n"
                + "Conclusion:\n"
                + "Thanks for watching! Don’t forget to like, share, and subscribe.";
    }

    // ================= CAPTION =================
    public static String generateCaption(String topic) {

        if (topic == null || topic.trim().isEmpty()) {
            return "Please enter a valid topic for caption generation.";
        }

        return "🔥 Boost your brand with " + topic + "!\n\n"
                + "✨ Smart strategy. Real results.\n"
                + "📈 Grow your reach and engagement.\n\n"
                + "#DigitalMarketing #SEO #Growth #DoTrybe";
    }
}
