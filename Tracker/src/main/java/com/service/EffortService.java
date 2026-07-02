package com.service;

import java.util.List;

import com.dto.EffortDto;
import com.entity.Effort;
import com.entity.User;

public interface EffortService {

	Effort saveEffort(EffortDto effortDto, User user);

	List<Effort> getMyEfforts(User user);
	
	 Effort getEffortById(Long id, User user);
	 
	 void deleteEffort(Long id, User user);
	 
	 void updateEffort(Long id, EffortDto effortDto, User user);
	 
	 List<Effort> getPendingEfforts();

	 void approveEffort(Long id);

	 void rejectEffort(Long id, String comments);
	 
	 double getTodayHours(User user);

	 double getWeeklyHours(User user);

	 long getPendingCount(User user);

	 long getApprovedCount(User user);

	 long getRejectedCount(User user);

	 long getTotalEfforts(User user);

	 List<Effort> getRecentEfforts(User user);

}
