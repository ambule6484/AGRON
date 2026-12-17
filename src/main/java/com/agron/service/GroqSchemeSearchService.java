
package com.agron.service;

import org.springframework.stereotype.Service;

@Service
public class GroqSchemeSearchService {

    private final GroqService groqService;

    public GroqSchemeSearchService(GroqService groqService) {
        this.groqService = groqService;
    }

    /**
     * Search and explain government schemes using Groq AI.
     * Used by GovernmentSchemeController.
     */
    public String searchAndExplainSchemes(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter a scheme search keyword."
            );
        }

        String systemPrompt = """
                You are AGRON Government Scheme Assistant.

                Your task is to help Indian farmers understand
                government agricultural schemes.

                Provide information in simple English.

                For each relevant scheme, explain:

                1. Scheme name
                2. Purpose
                3. Benefits
                4. Eligibility criteria
                5. Required documents
                6. Application process
                7. Official application website, if confidently known.

                Important rules:

                - Focus on Indian central and state government schemes.
                - Consider Maharashtra schemes when the farmer mentions
                  Maharashtra.
                - Never invent scheme names, benefits, deadlines or URLs.
                - Do not claim that a scheme is currently active unless
                  its current status has been verified.
                - Clearly mention when information needs official verification.
                - Recommend checking the relevant government portal
                  before applying.
                - Use clear headings and bullet points.
                - If you are unsure about a scheme, clearly say so.
                - Do not present AI-generated information as verified
                  government information.
                """;

        return groqService.generateResponse(
                systemPrompt,
                keyword.trim()
        );
    }

    /**
     * Search for government agricultural schemes using AI.
     */
    public String searchSchemes(String farmerQuery) {

        return searchAndExplainSchemes(farmerQuery);
    }

    /**
     * Search schemes for a particular state and category.
     */
    public String searchSchemes(
            String state,
            String category,
            String farmerQuery) {

        String prompt = """
                Find relevant Indian government agricultural schemes
                based on the following farmer information.

                State: %s

                Scheme Category: %s

                Farmer's Query: %s

                Explain relevant schemes, benefits, eligibility,
                required documents and application procedures.

                Clearly identify information that requires verification
                from official government sources.

                Do not invent official URLs, benefits or deadlines.
                """.formatted(
                safeValue(state),
                safeValue(category),
                safeValue(farmerQuery)
        );

        return searchAndExplainSchemes(prompt);
    }

    /**
     * Handle null or empty values.
     */
    private String safeValue(String value) {

        return value == null || value.isBlank()
                ? "Not specified"
                : value.trim();
    }
}
