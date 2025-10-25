package com.quick.carrentify.service.impl;

import com.quick.carrentify.dto.FeedbackDTO;
import com.quick.carrentify.entity.Feedback;
import com.quick.carrentify.repository.FeedbackRepository;
import com.quick.carrentify.service.FeedbackService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public FeedbackDTO submitFeedback(FeedbackDTO feedbackDTO) {
        Feedback feedback = modelMapper.map(feedbackDTO, Feedback.class);
        feedback = feedbackRepository.save(feedback);
        return modelMapper.map(feedback, FeedbackDTO.class);
    }
}
