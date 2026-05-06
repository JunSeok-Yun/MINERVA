package com.dumva.problem.core.problem.application.dto.query;

import lombok.Getter;
import lombok.Setter;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;

@Getter
@Setter
public class ProblemSearchRequest {
    private Integer page;
    private Integer size;

    private String search;
    private List<String> tags;
    private String tagLogic;

    private List<String> filterSubmitStatus;
    private List<String> filterLanguages;

    private String sortField;
    private String sortOrder;

    public ProblemOffsetPageRequest toOffsetRequest() {
        return new ProblemOffsetPageRequest(page, size);
    }

    public boolean hasSearch() {
        return StringUtils.hasText(search);
    }

    public boolean hasTags() {
        return !CollectionUtils.isEmpty(tags);
    }

    public boolean useAndTagLogic() {
        return "AND".equalsIgnoreCase(tagLogic);
    }

    public boolean hasLanguageFilter() {
        return !CollectionUtils.isEmpty(filterLanguages);
    }

    public boolean hasSubmitStatusFilter() {
        return !CollectionUtils.isEmpty(filterSubmitStatus);
    }


}
