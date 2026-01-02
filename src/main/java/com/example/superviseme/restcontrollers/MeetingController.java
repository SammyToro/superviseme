package com.example.superviseme.restcontrollers;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import com.example.superviseme.record.MeetingRecord;
import com.example.superviseme.service.MeetingService;

@RestController
@RequestMapping(name="Meeting Controller", value = "/meetings")
public class MeetingController {
	
	private final MeetingService meetingService;
	
	public MeetingController(MeetingService meetingService) {
		this.meetingService = meetingService;
	}
	
	@PostMapping(value = "/")
    public ResponseEntity<?> saveMeeting(@RequestBody MeetingRecord meetingDto){
        return meetingService.createMeeting(meetingDto);
    }

	@GetMapping(value = "/")
	public ResponseEntity<?> getAllMeetings() {
		return meetingService.getAllMeetings();
	}

	@GetMapping(value = "/calendar")
	public ResponseEntity<?> getAllCalendarMeetings() {
		return meetingService.getAllCalendarMeetings();
	}
	
	@GetMapping(value = "/upcoming")
	public ResponseEntity<?> getUpcomingMeetings(){
		return meetingService.getUpcomingMeetings();
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> updateMeeting(@PathVariable String id,
										   @RequestBody  MeetingRecord meeting) {
		return meetingService.update(id, meeting);
	}

}
