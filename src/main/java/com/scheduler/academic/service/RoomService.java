package com.scheduler.academic.service;

import com.scheduler.academic.dto.CreateRoomRequest;
import com.scheduler.academic.dto.RoomResponse;
import com.scheduler.academic.entity.Room;
import com.scheduler.academic.mapper.AcademicMapper;
import com.scheduler.academic.repo.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class RoomService {
  private final RoomRepository repo;
  private final AcademicMapper mapper;

  public RoomService(RoomRepository repo, AcademicMapper mapper) {
    this.repo = repo;
    this.mapper = mapper;
  }

  public RoomResponse create(CreateRoomRequest req) {
    if (repo.findByRoomCode(req.roomCode()).isPresent()) {
      throw new IllegalArgumentException("Room code already exists: " + req.roomCode());
    }
    var r = new Room(req.roomCode(), req.roomType(), req.capacity());
    r.setRoomName(req.roomName());
    r.setBuilding(req.building());
    return mapper.toResponse(repo.save(r));
  }

  @Transactional(readOnly = true)
  public List<RoomResponse> findAll() {
    return repo.findAll().stream().map(mapper::toResponse).toList();
  }
}
