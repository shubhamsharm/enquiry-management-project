package in.ashokit.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import in.ashokit.binding.DashBoardRepsonse;
import in.ashokit.binding.EnquiryForm;
import in.ashokit.binding.EnquirySearchCriteria;
import in.ashokit.constants.AppConstants;
import in.ashokit.entity.CourseEntity;
import in.ashokit.entity.EnqStatusEntity;
import in.ashokit.entity.StudentEnqEntity;
import in.ashokit.entity.UserDtlsEntity;
import in.ashokit.repo.CourseRepo;
import in.ashokit.repo.EnqStatusRepo;
import in.ashokit.repo.StudentEnqRepo;
import in.ashokit.repo.UserDtlsRepo;
import jakarta.servlet.http.HttpSession;

@Service
public class EnquiryServiceImpl implements EnquiryService {
	
	@Autowired
	private UserDtlsRepo userDtlsRepo;
	
	@Autowired
	private StudentEnqRepo enqRepo;
	
	@Autowired
	private CourseRepo courseRepo;
	
	@Autowired
	private EnqStatusRepo statusRepo;
	
	@Autowired
	private HttpSession session;

	@Override
	public List<String> getCourseNames() {
	    List<CourseEntity> findAll = 	courseRepo.findAll();
	    List<String> names = new ArrayList<>();
	    for(CourseEntity entity:findAll) {
	    	names.add(entity.getCourseName());
	    }
		return names;
	}

	@Override
	public List<String> getEnqStatus() {
		List<EnqStatusEntity> findAll =  statusRepo.findAll();
		List<String> names = new ArrayList<>();
		for(EnqStatusEntity entity: findAll) {
			names.add(entity.getStatusName());
			System.out.println(names);
		}
		return names;
	}

	@Override
	public DashBoardRepsonse getDashboardData(Integer userId) {
		
		DashBoardRepsonse response = new DashBoardRepsonse();
	 
		Optional<UserDtlsEntity> findById  = userDtlsRepo.findById(userId);
		if(findById.isPresent()) {
           UserDtlsEntity userEntity = findById.get();
           List<StudentEnqEntity> enquiries = userEntity.getEnquiries(); 
           
            Integer totalCount = enquiries.size();
           
            Integer enrolledCount =  enquiries.stream().filter(e->e.getEnqStatus().equals(AppConstants.ENQ_STATUS_ENROLLED)).collect(Collectors.toList()).size();
            
            Integer lostCount = enquiries.stream().filter(e->e.getEnqStatus().equals(AppConstants.ENQ_STATUS_LOST)).collect(Collectors.toList()).size();
           
            response.setTotalEnquriesCnt(totalCount);
            response.setEnrolledCnt(enrolledCount);
            response.setLostCnt(lostCount);
		}
		return response;
	}

	
	@Override
	public boolean saveEnquiry(EnquiryForm form) {
	    StudentEnqEntity enqEntity = new StudentEnqEntity();
	    BeanUtils.copyProperties(form, enqEntity);
	    Integer userId  =  (Integer)session.getAttribute(AppConstants.USER_ID);
	    UserDtlsEntity userEntity =  userDtlsRepo.findById(userId).get();
	    enqEntity.setUser(userEntity);
	    enqRepo.save(enqEntity);
		return true;
	}

	@Override
	public List<StudentEnqEntity> getEnquiries() {
		Integer userId =(Integer) session.getAttribute(AppConstants.USER_ID);
		Optional<UserDtlsEntity> findById = userDtlsRepo.findById(userId);
		if(findById.isPresent()) {
			UserDtlsEntity userDtlsEntity = findById.get();
			List<StudentEnqEntity> enquiries = userDtlsEntity.getEnquiries();
			return enquiries;
		}
		return null;
		
	}

	@Override
	public List<StudentEnqEntity> getFilteredEnqs(EnquirySearchCriteria criteria, Integer userId) {
		Optional<UserDtlsEntity> findById = userDtlsRepo.findById(userId);
		if(findById.isPresent()) {
			UserDtlsEntity userDtlsEntity = findById.get();
			List<StudentEnqEntity> enquiries = userDtlsEntity.getEnquiries();
			
			//filter logic
			if(null != criteria.getCourseName() && !"".equals(criteria.getCourseName())) {
				
			 enquiries = enquiries.stream()
				                  .filter(e -> e.getCourseName().equals(criteria.getCourseName()))
				                  .collect(Collectors.toList());
				
			}
			
			if(null != criteria.getEnqStatus() && !"".equals(criteria.getEnqStatus())) {
			enquiries = enquiries.stream()
				          .filter(e -> e.getEnqStatus().equals(criteria.getEnqStatus()))
				          .collect(Collectors.toList());
			}
			if(null != criteria.getClassMode() && !"".equals(criteria.getClassMode())) {
				enquiries = enquiries.stream()
						.filter(e -> e.getClassMode().equals(criteria.getClassMode()))
						.collect(Collectors.toList());
			}
			
			return enquiries;
		}
		return null;
	}

}
