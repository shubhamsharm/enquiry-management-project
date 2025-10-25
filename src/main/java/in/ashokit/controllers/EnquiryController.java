package in.ashokit.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import in.ashokit.binding.DashBoardRepsonse;
import in.ashokit.binding.EnquiryForm;
import in.ashokit.binding.EnquirySearchCriteria;
import in.ashokit.entity.StudentEnqEntity;
import in.ashokit.repo.StudentEnqRepo;
import in.ashokit.service.EnquiryService;
import jakarta.servlet.http.HttpSession;

@Controller
public class EnquiryController {
	
	@Autowired
	private EnquiryService enquiryService;
	
	@Autowired
	private HttpSession session;
	
	@Autowired
	private StudentEnqRepo repo;
	
	@GetMapping("/logout")
	public String logout() {
		session.invalidate();
		return "index";
	}
	
	@GetMapping("/dashboard")
	public String dashBoardPage(Model model) {
		Integer userId = (Integer)session.getAttribute("userId");
		DashBoardRepsonse dashboardData = enquiryService.getDashboardData(userId);
		model.addAttribute("dashboardData", dashboardData);
		return "dashboard";
	}
	
	@GetMapping("/enquiry")
	public String addEnquiryPage(Model model) {
		
		/*
		 * // get coursees from the drop down List<String> courses =
		 * enquiryService.getCourseNames();
		 * 
		 * //get enq status from drop down List<String> enqStatus =
		 * enquiryService.getEnqStatus();
		 * 
		 * // create binding class object
		 * 
		 * EnquiryForm formObj = new EnquiryForm();
		 * 
		 * // set data in model object model.addAttribute("courseNames", courses);
		 * model.addAttribute("enqStatus", enqStatus); model.addAttribute("formObj",
		 * formObj); return "add-enquiry";
		 */
		initForm(model);
		return "add-enquiry"; 
	}
	
	
	@PostMapping("/addEnq")
	public String addEnquiry(@ModelAttribute("formObj") EnquiryForm formObj , Model model) {
		System.out.println(formObj);
		boolean status = enquiryService.saveEnquiry(formObj);
		
		if(status){
			model.addAttribute("succMsg","enquiry Added ");
		}
		else {
			model.addAttribute("errMsg","Problem Occured");
		}
		
		return "add-enquiry";
	}
	
	public void initForm(Model model) {
		//get course form drop down
		List<String> courses = enquiryService.getCourseNames();
		// get enquiry status from drop down
		List<String> enqStatus =  enquiryService.getEnqStatus();
		// create binding class object
		EnquiryForm formObj = new EnquiryForm();
		// set data in model object
		model.addAttribute("courseNames",courses);
		model.addAttribute("enqStatus",enqStatus);
		model.addAttribute("formObj", formObj);
	}
	
	@GetMapping("/enquires")
	public String viewEnquiresPage(Model model) {
		initForm(model);
		List<StudentEnqEntity> enquiries = enquiryService.getEnquiries();
		model.addAttribute("enquiries", enquiries);
		return "view-enquiries";
	}
	
	@GetMapping("/filter-enquiries")
	public String getFilteredEnqs(@RequestParam("cname") String cname,
			@RequestParam("status") String status, 
			@RequestParam("mode") String mode, 
			Model model) {
		
		EnquirySearchCriteria criteria = new EnquirySearchCriteria();
		criteria.setCourseName(cname);
		criteria.setClassMode(mode);
		criteria.setEnqStatus(status);
		//System.out.println(criteria);
		
		Integer userId =(Integer) session.getAttribute("userId");
		List<StudentEnqEntity> filteredEnqs = enquiryService.getFilteredEnqs(criteria, userId);
		
		model.addAttribute("enquiries", filteredEnqs);
		
		return "filter-enquiries-page";
	}
	
	@GetMapping("/edit")
	public String editEnqs(@RequestParam("enqId") Integer enqId, Model model) {
		Optional<StudentEnqEntity> findById = repo.findById(enqId);
		initForm(model);
		if(findById.isPresent()) {
			StudentEnqEntity entity = findById.get();
			model.addAttribute("formObj", entity);
		}
		return "add-enquiry";
	}

}
