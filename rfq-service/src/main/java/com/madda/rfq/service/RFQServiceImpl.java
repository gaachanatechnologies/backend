package com.madda.rfq.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.madda.rfq.dto.CreateRFQRequest;
import com.madda.rfq.dto.RFQDto;
import com.madda.rfq.dto.UpdateRFQRequest;
import com.madda.rfq.exception.InvalidRFQStatusException;
import com.madda.rfq.exception.RFQNotFoundException;
import com.madda.rfq.mapper.RFQMapper;
import com.madda.rfq.model.RFQ;
import com.madda.rfq.model.RFQStatus;
import com.madda.rfq.repository.RFQRepository;

@Service
public class RFQServiceImpl implements RFQService {

    @Autowired
    private RFQRepository rfqRepository;

    @Autowired
    private RFQMapper rfqMapper;

    @Override
    public RFQDto createRFQ(CreateRFQRequest createRFQRequest) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        RFQ rfq = new RFQ();
        rfq.setTitle(createRFQRequest.getTitle());
        rfq.setDescription(createRFQRequest.getDescription());
        rfq.setUserId(userId);
        rfq.setAttachments(createRFQRequest.getAttachments());
        rfq.setDeadline(createRFQRequest.getDeadline());

        rfq = rfqRepository.save(rfq);

        return rfqMapper.toDto(rfq);
    }

    @Override
    public Page<RFQDto> getOpenRFQs(String status, String category, String subCategory, String deadline,
            String budgetRange, String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        RFQStatus rfqStatus = status != null ? RFQStatus.valueOf(status) : RFQStatus.PUBLISHED;
        Double minBudget = null;
        Double maxBudget = null;
        if (budgetRange != null) {
            String[] parts = budgetRange.split("-");
            minBudget = Double.parseDouble(parts[0]);
            maxBudget = Double.parseDouble(parts[1]);
        }
        return rfqRepository.search(rfqStatus, category, subCategory, deadline, minBudget, maxBudget, search, pageable)
                .map(rfqMapper::toDto);
    }

    @Override
    public RFQDto getRFQById(String id) {
        RFQ rfq = rfqRepository.findById(id)
                .orElseThrow(() -> new RFQNotFoundException("RFQ not found with id: " + id));
        return rfqMapper.toDto(rfq);
    }

    @Override
    public RFQDto updateRFQ(String id, UpdateRFQRequest updateRFQRequest) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        RFQ rfq = rfqRepository.findById(id)
                .orElseThrow(() -> new RFQNotFoundException("RFQ not found with id: " + id));

        if (!rfq.getUserId().equals(userId)) {
            throw new RFQNotFoundException("RFQ not found with id: " + id);
        }
        if (rfq.getStatus() != RFQStatus.DRAFT) {
            throw new InvalidRFQStatusException("RFQ can only be updated in DRAFT status.");
        }

        rfq.setTitle(updateRFQRequest.getTitle());
        rfq.setDescription(updateRFQRequest.getDescription());
        rfq.setAttachments(updateRFQRequest.getAttachments());
        rfq.setDeadline(updateRFQRequest.getDeadline());

        rfq = rfqRepository.save(rfq);

        return rfqMapper.toDto(rfq);
    }

    @Override
    public void deleteRFQ(String id) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        RFQ rfq = rfqRepository.findById(id)
                .orElseThrow(() -> new RFQNotFoundException("RFQ not found with id: " + id));

        if (!rfq.getUserId().equals(userId)) {
            throw new RFQNotFoundException("RFQ not found with id: " + id);
        }
        if (rfq.getStatus() != RFQStatus.DRAFT) {
            throw new InvalidRFQStatusException("RFQ can only be deleted in DRAFT status.");
        }

        rfqRepository.delete(rfq);
    }

    @Override
    public void publishRFQ(String id) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        RFQ rfq = rfqRepository.findById(id)
                .orElseThrow(() -> new RFQNotFoundException("RFQ not found with id: " + id));

        if (!rfq.getUserId().equals(userId)) {
            throw new RFQNotFoundException("RFQ not found with id: " + id);
        }
        if (rfq.getStatus() != RFQStatus.DRAFT) {
            throw new InvalidRFQStatusException("RFQ can only be published from DRAFT status.");
        }

        rfq.setStatus(RFQStatus.PUBLISHED);
        rfqRepository.save(rfq);
    }

    @Override
    public void closeRFQ(String id) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        RFQ rfq = rfqRepository.findById(id)
                .orElseThrow(() -> new RFQNotFoundException("RFQ not found with id: " + id));

        if (!rfq.getUserId().equals(userId)) {
            throw new RFQNotFoundException("RFQ not found with id: " + id);
        }
        if (rfq.getStatus() != RFQStatus.PUBLISHED) {
            throw new InvalidRFQStatusException("RFQ can only be closed from PUBLISHED status.");
        }

        rfq.setStatus(RFQStatus.CLOSED);
        rfqRepository.save(rfq);
    }
}
