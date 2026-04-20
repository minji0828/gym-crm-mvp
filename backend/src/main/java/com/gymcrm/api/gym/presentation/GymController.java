package com.gymcrm.api.gym.presentation;

import com.gymcrm.api.gym.application.GymResult;
import com.gymcrm.api.gym.application.GymService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gyms")
public class GymController {

    private final GymService gymService;

    public GymController(GymService gymService) {
        this.gymService = gymService;
    }

    @GetMapping("/current")
    public GymResult getCurrentGym() {
        return gymService.getCurrentGym();
    }
}
