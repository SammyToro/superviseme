package com.example.superviseme.service;


import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.example.superviseme.enums.MeetingState;
import com.example.superviseme.exceptionhandler.ResourceNotFoundException;
import com.example.superviseme.record.CalendarMeetingRecord;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.superviseme.entities.Meeting;
import com.example.superviseme.enums.MeetingDuration;
import com.example.superviseme.enums.MeetingType;
import com.example.superviseme.record.MeetingRecord;
import com.example.superviseme.repository.MeetingRepository;


@Service
public class MeetingService {
    private final MeetingRepository meetingRepository;

    MeetingService(MeetingRepository meetingRepository) {
        this.meetingRepository = meetingRepository;
    }

    public ResponseEntity<?> createMeeting(MeetingRecord meetingDto) {
        if (meetingDto == null)
            throw new IllegalArgumentException("Meeting object cannot be null");

        Meeting meeting = new Meeting();

        if (meetingDto.date() == null || meetingDto.time() == null)
            throw new IllegalArgumentException("Meeting date or time not provided");

        if(meetingDto.studentId() == null)
            throw new IllegalArgumentException("Student id cannot be null");

        return getResponseEntity(meetingDto, meeting);
    }

    public ResponseEntity<?> update(String id, MeetingRecord meetingDto) {
        if (meetingDto == null)
            throw new IllegalArgumentException("Meeting object cannot be null");

        Meeting meeting = meetingRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new ResourceNotFoundException("Meeting not found"));


        if (meetingDto.date() == null || meetingDto.time() == null)
            throw new IllegalArgumentException("Meeting date or time not provided");

        return getResponseEntity(meetingDto, meeting);


    }

    private ResponseEntity<?> getResponseEntity(MeetingRecord meetingDto, Meeting meeting) {
        if(meetingDto.agenda() == null)
            throw new IllegalArgumentException("Meeting agenda cannot be null");

        if(meetingDto.title() == null){
            throw new IllegalArgumentException("Meeting link cannot be null");
        }

        meeting.setMeetingStart(meetingDto.date().atTime(meetingDto.time()));

        meeting.setStudentId(meetingDto.studentId());

        MeetingType meetingType = MeetingType.values()[meetingDto.meetingType()];
        switch (meetingType) {
            case ONLINE -> meeting.setLink(meetingDto.link());
            case IN_PERSON -> meeting.setLocation(meetingDto.location());
            default -> throw new IllegalArgumentException("Unexpected value: " + meetingType);
        }

        meeting.setMeetingType(meetingType);

        meeting.setAgenda(meetingDto.agenda());

        meeting.setTitle(meetingDto.title());

        meeting.setMeetingState(MeetingState.PENDING);

        MeetingDuration duration = MeetingDuration.values()[meetingDto.duration()];
        meeting.setMeetingDuration(duration);

        if (isAvailable(meeting.getMeetingStart(), meeting.getMeetingDuration().getDuration())) {
            meeting = meetingRepository.save(meeting);
            return ResponseEntity.ok(meeting);
        } else {
            return ResponseEntity.ok("Meeting slot is booked, Try another time");
        }
    }

    public ResponseEntity<?> getAllMeetings(){
        List<Meeting> meetings =  meetingRepository.findAll();
        if(!meetings.isEmpty()) {
            return ResponseEntity.ok(meetings);
        }
        return ResponseEntity.ok("There are not meetings scheduled");
    }

    public ResponseEntity<?> getAllCalendarMeetings(){
        List<Meeting> meetings =  meetingRepository.findAll();
        if(!meetings.isEmpty()) {
            List <CalendarMeetingRecord> calendarMeetingRecords = meetings.stream().map(
                    m -> new CalendarMeetingRecord(
                            m.getId().toString(),
                            m.getTitle(),
                            m.getMeetingStart(),
                            m.getMeetingStart().plus(m.getMeetingDuration().getDuration())
            )).toList();
            return ResponseEntity.ok(calendarMeetingRecords);
        }
        return ResponseEntity.ok("There are not meetings scheduled");
    }


	public ResponseEntity<?> getUpcomingMeetings(){
		List<Meeting> meeting =  meetingRepository.findByMeetingStartAfter(LocalDateTime.now());
		if(!meeting.isEmpty()) {
			return ResponseEntity.ok(meeting);
		}
		return ResponseEntity.ok(0);
	}

	private boolean overlaps(Meeting meeting,LocalDateTime newStart, Duration newDuration) {
        LocalDateTime newEnd = newStart.plus(newDuration);
        return !newEnd.isBefore(meeting.getMeetingStart()) && !newStart.isAfter(meeting.getMeetingStart().plus(meeting.getMeetingDuration().getDuration()));
    }

    public boolean isAvailable(LocalDateTime start, Duration duration) {
        List<Meeting> meetings = meetingRepository.findAll();
        for (Meeting meeting : meetings) {
            if (overlaps(meeting, start, duration)) {
                return false;
            }
        }
        return true;
    }


}
