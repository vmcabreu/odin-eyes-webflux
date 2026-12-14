package com.example.webfluxdemo.simulator;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.webfluxdemo.simulator.AlertTrafficSimulator.SimulatorStatus;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/simulator")
public class SimulatorController {

	private final AlertTrafficSimulator simulator;

	public SimulatorController(AlertTrafficSimulator simulator) {
		this.simulator = simulator;
	}

	@GetMapping
	public Mono<SimulatorStatus> status() {
		return Mono.fromCallable(simulator::status);
	}

	@PostMapping("/start")
	public Mono<SimulatorStatus> start() {
		return Mono.fromCallable(simulator::start);
	}

	@PostMapping("/stop")
	public Mono<SimulatorStatus> stop() {
		return Mono.fromCallable(simulator::stop);
	}
}
