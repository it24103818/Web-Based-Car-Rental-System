package com.quick.carrentify.service.impl;

import com.quick.carrentify.dto.FaqDTO;
import com.quick.carrentify.entity.Faq;
import com.quick.carrentify.exception.ResourceNotFoundException;
import com.quick.carrentify.repository.FaqRepository;
import com.quick.carrentify.service.FaqService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FaqServiceImpl implements FaqService {

    @Autowired
    private FaqRepository faqRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public List<FaqDTO> getAllFaqs() {
        return faqRepository.findAll().stream()
                .map(faq -> modelMapper.map(faq, FaqDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public FaqDTO getFaqById(Long id) {
        Faq faq = faqRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FAQ", "id", id));
        return modelMapper.map(faq, FaqDTO.class);
    }

    @Override
    public FaqDTO createFaq(FaqDTO faqDTO) {
        Faq faq = modelMapper.map(faqDTO, Faq.class);
        faq = faqRepository.save(faq);
        return modelMapper.map(faq, FaqDTO.class);
    }

    @Override
    public FaqDTO updateFaq(FaqDTO faqDTO) {
        Faq existingFaq = faqRepository.findById(faqDTO.getId())
                .orElseThrow(() -> new ResourceNotFoundException("FAQ", "id", faqDTO.getId()));
        modelMapper.map(faqDTO, existingFaq);
        existingFaq = faqRepository.save(existingFaq);
        return modelMapper.map(existingFaq, FaqDTO.class);
    }

    @Override
    public void deleteFaq(Long id) {
        if (!faqRepository.existsById(id)) {
            throw new ResourceNotFoundException("FAQ", "id", id);
        }
        faqRepository.deleteById(id);
    }
}
