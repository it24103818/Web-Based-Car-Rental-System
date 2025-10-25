package com.quick.carrentify.service;

import com.quick.carrentify.dto.FaqDTO;

import java.util.List;

public interface FaqService {
    List<FaqDTO> getAllFaqs();
    FaqDTO getFaqById(Long id);
    FaqDTO createFaq(FaqDTO faqDTO);
    FaqDTO updateFaq(FaqDTO faqDTO);
    void deleteFaq(Long id);
}
