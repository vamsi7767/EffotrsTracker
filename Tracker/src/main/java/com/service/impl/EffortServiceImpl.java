package com.service.impl;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.dto.EffortDto;
import com.entity.Effort;
import com.entity.EffortStatus;
import com.entity.User;
import com.exception.BusinessValidationException;
import com.repository.EffortRepository;
import com.service.AuditLogService;
import com.service.EffortService;

@Service
public class EffortServiceImpl implements EffortService {

	private final EffortRepository effortRepository;

	private final AuditLogService auditLogService;

	public EffortServiceImpl(EffortRepository effortRepository, AuditLogService auditLogService) {

		this.effortRepository = effortRepository;
		this.auditLogService = auditLogService;
	}

	@Override
	public Effort saveEffort(EffortDto effortDto, User user) {

		validateWorkDate(effortDto);
		validateTime(effortDto);
		validateOverlap(effortDto, user, null);

		long minutes = Duration.between(effortDto.getStartTime(), effortDto.getEndTime()).toMinutes();

		double currentHours = Math.round((minutes / 60.0) * 100.0) / 100.0;

		validateDailyHours(effortDto, user, currentHours, null);

		Effort effort = new Effort();

		effort.setWorkDate(effortDto.getWorkDate());
		effort.setStartTime(effortDto.getStartTime());
		effort.setEndTime(effortDto.getEndTime());
		effort.setTotalHours(currentHours);
		effort.setDescription(effortDto.getDescription());
		effort.setReason(effortDto.getReason());
		effort.setUser(user);

		auditLogService.saveLog(user.getFirstName(), "EFFORT", "Created Effort");
		return effortRepository.save(effort);
	}

	@Override
	public List<Effort> getMyEfforts(User user) {
		return effortRepository.findByUserOrderByWorkDateDesc(user);
	}

	private void validateWorkDate(EffortDto effortDto) {
		if (effortDto.getWorkDate().isAfter(LocalDate.now())) {
			throw new BusinessValidationException("Future work dates are not allowed.");
		}
	}

	private void validateTime(EffortDto effortDto) {
		if (!effortDto.getEndTime().isAfter(effortDto.getStartTime())) {
			throw new BusinessValidationException("End Time must be greater than Start Time.");
		}
	}

	private void validateOverlap(EffortDto effortDto, User user, Long excludeEffortId) {

		List<Effort> efforts = effortRepository.findByUserAndWorkDate(user, effortDto.getWorkDate());

		for (Effort existing : efforts) {

// Ignore the current record while editing
			if (excludeEffortId != null && existing.getId().equals(excludeEffortId)) {
				continue;
			}

			boolean overlap = effortDto.getStartTime().isBefore(existing.getEndTime())
					&& effortDto.getEndTime().isAfter(existing.getStartTime());

			if (overlap) {
				throw new BusinessValidationException("Time overlaps with an existing effort ("
						+ existing.getStartTime() + " - " + existing.getEndTime() + ").");
			}
		}
	}

	private void validateDailyHours(EffortDto effortDto, User user, double currentHours, Long excludeEffortId) {

		List<Effort> efforts = effortRepository.findByUserAndWorkDate(user, effortDto.getWorkDate());

		double totalHours = currentHours;

		for (Effort effort : efforts) {

			if (excludeEffortId != null && effort.getId().equals(excludeEffortId)) {
				continue;
			}

			totalHours += effort.getTotalHours();
		}

		if (totalHours > 9 && (effortDto.getReason() == null || effortDto.getReason().trim().isEmpty())) {

			throw new BusinessValidationException("Reason is mandatory when daily working hours exceed 9.");
		}
	}

	@Override
	public Effort getEffortById(Long id, User user) {

		return effortRepository.findByIdAndUser(id, user)
				.orElseThrow(() -> new BusinessValidationException("Effort not found."));

	}

	@Override
	public void deleteEffort(Long id, User user) {

		Effort effort = getEffortById(id, user);

		if (effort.getStatus() != EffortStatus.PENDING) {

			throw new BusinessValidationException("Only pending efforts can be deleted.");

		}

		auditLogService.saveLog(user.getLastName(), "EFFORT", "Deleted Effort");

		effortRepository.delete(effort);

	}

	@Override
	public void updateEffort(Long id, EffortDto dto, User user) {

		Effort effort = getEffortById(id, user);

		if (effort.getStatus() != EffortStatus.PENDING) {
			throw new BusinessValidationException("Only pending efforts can be edited.");
		}

		validateWorkDate(dto);
		validateTime(dto);
		validateOverlap(dto, user, id);

		long minutes = Duration.between(
		        dto.getStartTime(),
		        dto.getEndTime())
		        .toMinutes();

		double hours =
		        Math.round((minutes / 60.0) * 100.0) / 100.0;
		validateDailyHours(dto, user, hours, id);

		effort.setWorkDate(dto.getWorkDate());
		effort.setStartTime(dto.getStartTime());
		effort.setEndTime(dto.getEndTime());
		effort.setDescription(dto.getDescription());
		effort.setReason(dto.getReason());
		effort.setTotalHours(hours);

		auditLogService.saveLog(user.getFirstName(), "EFFORT", "Updated Effort");

		effortRepository.save(effort);
	}

	@Override
	public List<Effort> getPendingEfforts() {

		return effortRepository.findByStatusOrderByWorkDateDesc(EffortStatus.PENDING);

	}

	@Override
	public void approveEffort(Long id) {

		Effort effort = effortRepository.findById(id)
				.orElseThrow(() -> new BusinessValidationException("Effort not found"));

		effort.setStatus(EffortStatus.APPROVED);
		auditLogService.saveLog("Manager", "APPROVAL", "Approved Effort");

		effortRepository.save(effort);

	}

	@Override
	public void rejectEffort(Long id, String comments) {

		Effort effort = effortRepository.findById(id)
				.orElseThrow(() -> new BusinessValidationException("Effort not found"));

		effort.setStatus(EffortStatus.REJECTED);

		effort.setManagerComments(comments);

		auditLogService.saveLog("Manager", "APPROVAL", "Rejected Effort");

		effortRepository.save(effort);

	}

	@Override
	public double getTodayHours(User user) {

	    double hours = effortRepository
	            .findByUserAndWorkDate(user, LocalDate.now())
	            .stream()
	            .mapToDouble(Effort::getTotalHours)
	            .sum();

	    return Math.round(hours * 100.0) / 100.0;
	}

	@Override
	public double getWeeklyHours(User user) {

	    LocalDate today = LocalDate.now();
	    LocalDate start = today.minusDays(6);

	    double hours = effortRepository
	            .findByUserAndWorkDateBetween(user, start, today)
	            .stream()
	            .mapToDouble(Effort::getTotalHours)
	            .sum();

	    return Math.round(hours * 100.0) / 100.0;
	}

	@Override
	public long getPendingCount(User user) {
		return effortRepository.countByUserAndStatus(user, EffortStatus.PENDING);
	}

	@Override
	public long getApprovedCount(User user) {
		return effortRepository.countByUserAndStatus(user, EffortStatus.APPROVED);
	}

	@Override
	public long getRejectedCount(User user) {
		return effortRepository.countByUserAndStatus(user, EffortStatus.REJECTED);
	}

	@Override
	public long getTotalEfforts(User user) {
		return effortRepository.countByUser(user);
	}

	@Override
	public List<Effort> getRecentEfforts(User user) {
		return effortRepository.findTop5ByUserOrderByWorkDateDesc(user);
	}

}