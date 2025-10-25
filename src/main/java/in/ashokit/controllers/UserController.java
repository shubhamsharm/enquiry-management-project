package in.ashokit.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import in.ashokit.binding.LoginForm;
import in.ashokit.binding.SignUpForm;
import in.ashokit.binding.UnlockForm;
import in.ashokit.service.UserService;
import jakarta.servlet.http.HttpSession;


@Controller
public class UserController {
	
	@Autowired
	private UserService userService;
	
	@Autowired
	HttpSession session;
	
	@PostMapping("/signup")
	public String handleSignUp(SignUpForm form,Model model) {
		
		boolean status = userService.signUp(form);
		 model.addAttribute("user", new SignUpForm());
		if(status) {
			model.addAttribute("succMsg", "Check Your Email");
		}
		else {
			model.addAttribute("errMsg", "Choose Different Mail");
		}
		
		return "signup";
	}
	
	@GetMapping("/login")
	public String loginPage(Model model) {
		model.addAttribute("loginForm",new LoginForm());
		return "login";
	}
	
	@PostMapping("/login")
	public String login(@ModelAttribute("loginForm") LoginForm loginForm,Model model) {
		
		String status = userService.login(loginForm);
		if(status.contains("success")) {
			// return dashboard
			return "redirect:/dashboard";
		}
		
		model.addAttribute("errMsg", status);
		
		return "login";
	}
	
	@GetMapping("/signup")
	public String signUpPage(Model model) {
		model.addAttribute("user", new SignUpForm());
		return "signup";
	}
	
	@GetMapping("/unlock")
	public String unlockPage(@RequestParam("email") String email,Model model) {
		UnlockForm unlockObject =  new UnlockForm();
		unlockObject.setEmail(email);
		model.addAttribute("unlock", unlockObject);
		return "unlock";
	}
	
	@PostMapping("/unlock")
	public String unlockUserAccount(@ModelAttribute("unlock") UnlockForm unlock,Model model) {
		
		if(unlock.getNewPwd().equals(unlock.getConfirmPwd())) {
			boolean status = userService.unlockAccounnt(unlock);
			if(status) {
				model.addAttribute("succMsg", "Your Account Unlocked");
			}
			else {
				model.addAttribute("errMsg", "Given Temp Password is Incorrect");
			}
		}
		else {
			model.addAttribute("errMsg", "New Pass and Confirm Pass Should be same");
		}
		
		return "unlock";
	}
	
	@GetMapping("/forgot")
	public  String forgotPwdage() {
		return "forgotPwd";
	}
	
	@PostMapping("/forgotPwd")
	public String forgotPwd(@RequestParam("email")String email,Model model) {
		boolean status = userService.forgotPwd(email);
		if(status) {
			model.addAttribute("succMsg", "Pwd sent to your email");
		}
		else {
			model.addAttribute("errMsg", "Invalid Email");
		}
		return "forgotPwd";
	}
	
	
	

}
