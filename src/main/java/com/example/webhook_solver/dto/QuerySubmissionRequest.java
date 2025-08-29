package com.example.webhook_solver.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class QuerySubmissionRequest {

    @JsonProperty("finalQuery")
    private String finalQuery;

    public QuerySubmissionRequest() {}

    public QuerySubmissionRequest(String finalQuery) {
        this.finalQuery = finalQuery;
    }

    public String getFinalQuery() {
        return finalQuery;
    }

    public void setFinalQuery(String finalQuery) {
        this.finalQuery = finalQuery;
    }

    @Override
    public String toString() {
        return "QuerySubmissionRequest{" +
                "finalQuery='" + finalQuery + '\'' +
                '}';
    }
}