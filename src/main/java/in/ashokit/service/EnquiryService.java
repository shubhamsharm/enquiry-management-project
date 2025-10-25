package in.ashokit.service;

import in.ashokit.binding.DashBoardRepsonse;
import in.ashokit.binding.EnquiryForm;
import in.ashokit.binding.EnquirySearchCriteria;
import in.ashokit.entity.StudentEnqEntity;

import java.util.*;

public interface EnquiryService {
	
	public List<String> getCourseNames();
	
	public List<String> getEnqStatus();
	
	public DashBoardRepsonse getDashboardData(Integer userId);
	
	public boolean saveEnquiry(EnquiryForm form);
	
    public List<StudentEnqEntity> getEnquiries();
	
	public List<StudentEnqEntity> getFilteredEnqs(EnquirySearchCriteria criteria, Integer userId);
	
	
}
