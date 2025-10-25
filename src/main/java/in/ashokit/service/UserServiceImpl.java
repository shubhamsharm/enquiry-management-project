package in.ashokit.service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import in.ashokit.binding.LoginForm;
import in.ashokit.binding.SignUpForm;
import in.ashokit.binding.UnlockForm;
import in.ashokit.constants.AppConstants;
import in.ashokit.entity.UserDtlsEntity;
import in.ashokit.repo.UserDtlsRepo;
import in.ashokit.util.EmailUtils;
import in.ashokit.util.PwdUtils;
import jakarta.servlet.http.HttpSession;

@Service
public class UserServiceImpl  implements UserService{
	
	@Autowired
	private UserDtlsRepo userDtlsRepo;
	
	@Autowired
	private EmailUtils emailUtils;
	
	@Autowired
	HttpSession session;
	

	@Override
	public String login(LoginForm form) {
		UserDtlsEntity entity = userDtlsRepo.findByEmailAndPwd(form.getEmail(),form.getPwd()); 
		
		if(entity == null) {
			return AppConstants.INVALID_CREDENTAILS_MESSAGE ;
		}
		
		if(entity.getAccStatus().equals(AppConstants.STR_LOCKED)) {
			return AppConstants.STR_ACC_LOCKED_MSG;
		}
		
		// create session and store user data in session
		session.setAttribute(AppConstants.USER_ID, entity.getUserId());
		
		return AppConstants.STR_SUCCESS;
	}

	@Override
	public boolean signUp(SignUpForm form) {
		
		UserDtlsEntity user =  userDtlsRepo.findByEmail(form.getEmail());
		
		if(user!=null) {
			return false;
		}
		
		// TODO: Copy data from Binding object to entity object
		
		UserDtlsEntity entity = new UserDtlsEntity();
		BeanUtils.copyProperties(form, entity);
		
		// TODO: Generate random pwd and set to Object
		
		String tempPwd = PwdUtils.generateRandomPassword();
		entity.setPwd(tempPwd);
		
		// TODO: set account status as locked
		entity.setAccStatus(AppConstants.STR_LOCKED);
		
		// TODO:  insert record
		userDtlsRepo.save(entity);
		
		// TODO: Send Email  
		
		String to = form.getEmail();
		String subject = AppConstants.UNLOCK_EMAIL_SUBJECT;
		StringBuffer body =  new StringBuffer("");
		body.append("<h1>Use Below Temporary Password To Unlock Your Account</h1>");
		body.append("Temporary pwd : "+tempPwd);
		body.append("</br>");
		String encodedEmail = URLEncoder.encode(to, StandardCharsets.UTF_8);
		body.append("<a href=\"http://localhost:8091/unlock?email=" + encodedEmail + "\">Click Here To Unlock Your Account</a>");
		//body.append("<a href=\"http://localhost:8080/unlock?email="+to+"\">Click Here To Unlock Your Account</a>");
		//String body = "<h1>Use Below Temporary Password</>";
		
		emailUtils.sendEmail(to, subject, body.toString());
		
		return true;
	}

	@Override
	public boolean unlockAccounnt(UnlockForm form) {
		
		 
	    UserDtlsEntity entity =   userDtlsRepo.findByEmail(form.getEmail());
	    if(entity.getPwd().equals(form.getTempPwd())) {
	     entity.setPwd(form.getNewPwd());
	     entity.setAccStatus(AppConstants.STR_UNLOCKED); 	
	     userDtlsRepo.save(entity);
	     return true;
	    }
	    else {
	    	return false;
	    }
		
	}

	@Override
	public boolean forgotPwd(String email) {
	      	// First check data present in db for given email
		   UserDtlsEntity entity  = userDtlsRepo.findByEmail(email);
	     	// if record not available then send error message
		   if(entity == null) {
			   return false ;
		   }
		   // if record available then send pwd to email and sucess message
		   
		   String subject = "Recover Password";
		   String body = "Your Passwd::"+ entity.getPwd();
		   emailUtils.sendEmail(email, subject, body);
		
		
		
		return true ;
	}

}
