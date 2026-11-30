package com.app.silhouette.event;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/event")
public class EventController {
	
	private final FoodTestResultService foodTestResultService;
	private final LoveValueTestResultService loveValueTestResultService;
	private final MBTITestResultService mBTITestResultService;
	private final EventSpecialService eventSpecialService;
	
	public EventController(FoodTestResultService foodTestResultService, LoveValueTestResultService loveValueTestResultService 
			,MBTITestResultService mBTITestResultService, EventSpecialService eventSpecialService) {
		this.foodTestResultService = foodTestResultService;
		this.loveValueTestResultService = loveValueTestResultService;
		this.mBTITestResultService = mBTITestResultService;
		this.eventSpecialService = eventSpecialService;
	}
	
	@PostMapping("/food-test")
	public ResponseEntity<?> saveFoodTestResult(@RequestAttribute("id") String loginId, @RequestBody FoodTestResultDTO dto) {
		try {
			foodTestResultService.saveResult(loginId, dto);
			return ResponseEntity.ok(Map.of(
				"success", true,
				"message", "음식 성향 테스트 결과가 저장되었습니다."
			));
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Map.of(
				"success", false,
				"message", e.getMessage()
			));
		}
	}

	@GetMapping("/food-test/latest")
	public ResponseEntity<?> getLatestFoodTestResult(@RequestAttribute("id") String loginId) {
		try {
			FoodTestResultDTO result = foodTestResultService.getLatestResult(loginId);
			return ResponseEntity.ok(result);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Map.of(
				"success", false,
				"message", e.getMessage()
			));
		}
	}

	@PostMapping("/love-value-test")
	public ResponseEntity<?> saveLoveValueTestResult(@RequestAttribute("id") String loginId, @RequestBody LoveValueTestResultDTO loveValueTestResultDto) {
		try {
			loveValueTestResultService.saveLoveValueTestResult(loginId, loveValueTestResultDto);
			return ResponseEntity.ok(Map.of("success", true, "message", "연애 가치관 진단 결과가 저장되었습니다."));
		} catch (Exception e){
			return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
		}
	}

	@GetMapping("/love-value-test/latest")
	public ResponseEntity<?> getLatestLoveValueTestResult(@RequestAttribute("id") String loginId) {
		try {
			LoveValueTestResultDTO result = loveValueTestResultService.getLatestResult(loginId);
			return ResponseEntity.ok(result);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
		}
	}

	@PostMapping("/mbti-test")
	public ResponseEntity<?> saveMBTITestResult(@RequestAttribute("id") String loginId, @RequestBody MBTITestResultDTO mBTITestResultDto) {
		try {
			mBTITestResultService.saveMBTITestResult(loginId, mBTITestResultDto);
			return ResponseEntity.ok(Map.of("success", true, "message", "MBTI 연애 스타일 결과가 저장되었습니다."));
		} catch (Exception e){
			return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
		}
	}

	@GetMapping("/mbti-test/latest")
	public ResponseEntity<?> getLatestMBTITestResult(@RequestAttribute("id") String loginId) {
		try {
			MBTITestResultDTO result = mBTITestResultService.getLatestResult(loginId);
			return ResponseEntity.ok(result);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
		}
	}

	@PostMapping("/roulette")
	public ResponseEntity<?> spinDailyRoulette(@RequestAttribute("id") String loginId) {
		try {
			return ResponseEntity.ok(eventSpecialService.spinDailyRoulette(loginId));
		} catch (IllegalStateException | IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(Map.of(
				"success", false,
				"message", e.getMessage()
			));
		}
	}

	@PostMapping("/all-tests-reward")
	public ResponseEntity<?> claimAllTestsReward(@RequestAttribute("id") String loginId) {
		try {
			return ResponseEntity.ok(eventSpecialService.claimAllTestsReward(loginId));
		} catch (IllegalStateException | IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(Map.of(
				"success", false,
				"message", e.getMessage()
			));
		}
	}

	@GetMapping("/quest-status")
	public ResponseEntity<?> getQuestStatus(@RequestAttribute("id") String loginId) {
		try {
			return ResponseEntity.ok(eventSpecialService.getQuestStatus(loginId));
		} catch (IllegalStateException | IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(Map.of(
				"success", false,
				"message", e.getMessage()
			));
		}
	}

	@PostMapping("/first-chat-reward")
	public ResponseEntity<?> claimFirstBlindChatReward(@RequestAttribute("id") String loginId) {
		try {
			return ResponseEntity.ok(eventSpecialService.claimFirstBlindChatReward(loginId));
		} catch (IllegalStateException | IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(Map.of(
				"success", false,
				"message", e.getMessage()
			));
		}
	}
}
