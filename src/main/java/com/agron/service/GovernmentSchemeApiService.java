
package com.agron.service;

import com.agron.entity.GovernmentScheme;
import com.agron.repository.GovernmentSchemeRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class GovernmentSchemeApiService {

    private static final Logger logger =
            LoggerFactory.getLogger(GovernmentSchemeApiService.class);

    private final GovernmentSchemeRepository schemeRepository;
    private final RestClient restClient;

    @Value("${agron.schemes.api-url:}")
    private String apiUrl;

    @Value("${agron.schemes.api-key:}")
    private String apiKey;

    @Value("${agron.schemes.resource-id:}")
    private String resourceId;

    public GovernmentSchemeApiService(
            GovernmentSchemeRepository schemeRepository,
            RestClient.Builder restClientBuilder) {

        this.schemeRepository = schemeRepository;
        this.restClient = restClientBuilder.build();
    }

    /**
     * Fetch records from data.gov.in.
     */
    public List<GovernmentScheme> fetchGovernmentSchemes() {

        if (apiUrl == null || apiUrl.isBlank()) {
            throw new IllegalStateException(
                    "Government API URL is not configured.");
        }

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Government API key is not configured.");
        }

        try {

            UriComponentsBuilder uriBuilder =
                    UriComponentsBuilder.fromUriString(apiUrl)
                            .queryParam("api-key", apiKey)
                            .queryParam("format", "json")
                            .queryParam("limit", 100);

            if (resourceId != null && !resourceId.isBlank()) {
                uriBuilder.queryParam("filters[resource_id]", resourceId);
            }

            URI requestUri = uriBuilder.build().encode().toUri();

            logger.info("Fetching government scheme records from data.gov.in");

            Map<String, Object> response = restClient.get()
                    .uri(requestUri)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (response == null) {
                logger.warn("Government API returned an empty response.");
                return List.of();
            }

            Object recordsObject = response.get("records");

            if (!(recordsObject instanceof List<?> records)) {
                logger.warn("API response does not contain a records array.");
                return List.of();
            }

            List<GovernmentScheme> schemes = new ArrayList<>();

            for (Object record : records) {

                if (!(record instanceof Map<?, ?> recordMap)) {
                    continue;
                }

                GovernmentScheme scheme = convertRecord(recordMap);

                if (scheme != null) {
                    schemes.add(scheme);
                }
            }

            logger.info(
                    "Fetched {} records from government API.",
                    schemes.size());

            return schemes;

        } catch (RestClientException exception) {

            logger.error(
                    "Government API request failed: {}",
                    exception.getMessage());

            throw new IllegalStateException(
                    "Unable to fetch records from data.gov.in. "
                            + "Check the API URL, API key and resource access.",
                    exception);
        }
    }

    /**
     * Convert an API record into a GovernmentScheme entity.
     *
     * This dataset contains fund allocation and utilization details,
     * not a complete government scheme directory.
     */
    private GovernmentScheme convertRecord(Map<?, ?> record) {

        String year = getValue(record,
                "year", "Year", "financial_year", "financial year");

        String allocated = getValue(record,
                "funds_allocated", "Funds Allocated",
                "funds allocated");

        String utilized = getValue(record,
                "funds_utilized", "Funds Utilized",
                "funds utilized");

        String schemeName =
                "Agri-Clinics and Agri-Business Centres (ACABC) Scheme";

        if (year != null && !year.isBlank()) {
            schemeName += " - " + year;
        }

        GovernmentScheme scheme = new GovernmentScheme();

        scheme.setName(schemeName);

        scheme.setDescription(
                "Government dataset record containing fund allocation "
                        + "and utilization information. "
                        + "Year: " + safeValue(year)
                        + ". Allocated funds: " + safeValue(allocated)
                        + ". Utilized funds: " + safeValue(utilized)
                        + ". Complete API record: " + record);

        scheme.setCategory("Agriculture");

        scheme.setDepartment("Ministry of Agriculture");

        scheme.setMinistry("Ministry of Agriculture and Farmers Welfare");

        scheme.setBenefit(
                "Supports Agri-Clinics and Agri-Business Centres.");

        scheme.setStatus("ACTIVE");

        return scheme;
    }

    /**
     * Read a value using possible API field names.
     */
    private String getValue(Map<?, ?> record, String... possibleKeys) {

        for (String key : possibleKeys) {

            Object value = record.get(key);

            if (value != null) {
                return value.toString();
            }
        }

        return null;
    }

    private String safeValue(String value) {
        return value == null || value.isBlank()
                ? "Not provided in dataset"
                : value;
    }

    /**
     * Synchronize API records with MySQL.
     */
    @Transactional
    public int syncGovernmentSchemes() {

        List<GovernmentScheme> schemes = fetchGovernmentSchemes();

        if (schemes.isEmpty()) {
            logger.warn("No records available for synchronization.");
            return 0;
        }

        schemeRepository.saveAll(schemes);

        logger.info(
                "Successfully synchronized {} government records.",
                schemes.size());

        return schemes.size();
    }

    /**
     * Get all saved government schemes.
     */
    public List<GovernmentScheme> getAllGovernmentSchemes() {

        return schemeRepository.findAll();
    }
}
