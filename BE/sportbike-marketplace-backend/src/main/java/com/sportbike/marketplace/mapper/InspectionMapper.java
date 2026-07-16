package com.sportbike.marketplace.mapper;

import com.sportbike.marketplace.dto.InspectionDtos;
import com.sportbike.marketplace.entity.InspectionDetail;
import com.sportbike.marketplace.entity.InspectionMedia;
import com.sportbike.marketplace.entity.InspectionReport;
import com.sportbike.marketplace.entity.InspectionRequest;
import com.sportbike.marketplace.repository.InspectionDetailRepository;
import com.sportbike.marketplace.repository.InspectionMediaRepository;
import com.sportbike.marketplace.repository.InspectionReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InspectionMapper {
    private final InspectionReportRepository reportRepository;
    private final InspectionDetailRepository detailRepository;
    private final InspectionMediaRepository mediaRepository;

    public InspectionDtos.InspectionResponse toResponse(InspectionRequest request) {
        var report = reportRepository.findByRequest_Id(request.getId()).map(this::report).orElse(null);
        return new InspectionDtos.InspectionResponse(request.getId(), request.getRequester().getId(),
                request.getListing().getId(), request.getListing().getTitle(),
                request.getInspector() == null ? null : request.getInspector().getId(),
                request.getRequestedDate(), request.getScheduledDate(), request.getInspectionLocation(),
                request.getCustomerNote(), request.getEstimatedFee(), request.getStatus(), report);
    }

    public InspectionDtos.ReportResponse report(InspectionReport report) {
        var details = detailRepository.findByReport_Id(report.getId()).stream().map(this::detail).toList();
        var media = mediaRepository.findByReport_Id(report.getId()).stream().map(this::media).toList();
        return new InspectionDtos.ReportResponse(report.getId(), report.getReportCode(),
                report.getOverallScore(), report.getResult(), report.getSummary(),
                report.getRecommendation(), report.getReportFileUrl(), report.getInspectedAt(),
                details, media);
    }

    private InspectionDtos.DetailResponse detail(InspectionDetail item) {
        return new InspectionDtos.DetailResponse(item.getId(), item.getComponentName(), item.getScore(),
                item.getConditionDescription(), item.isIssueFound(), item.getRecommendation());
    }

    private InspectionDtos.MediaResponse media(InspectionMedia item) {
        return new InspectionDtos.MediaResponse(item.getId(), item.getMediaUrl(), item.getMediaType(),
                item.getDescription());
    }
}
