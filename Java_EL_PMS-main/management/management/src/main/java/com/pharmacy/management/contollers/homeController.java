package com.pharmacy.management.contollers;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

import com.pharmacy.management.DTO.SaleRequest;
import com.pharmacy.management.models.Sale;
import com.pharmacy.management.services.HomeService;
import com.pharmacy.management.services.PharmacyService;
import com.pharmacy.management.repository.StockRepository;
@Controller
public class homeController {
	private final HomeService homeService;
	private final PharmacyService pharmacyService;
	private final StockRepository stockRepository;
	private final String expertRecipient;

	public homeController(HomeService homeService, PharmacyService pharmacyService,
			StockRepository stockRepository,
			@Value("${app.mail.expert-recipient:}") String expertRecipient) {
		this.homeService = homeService;
		this.pharmacyService = pharmacyService;
		this.stockRepository = stockRepository;
		this.expertRecipient = expertRecipient;
	}

	@GetMapping({"/", "/login"})
    public String showLoginPage() {
        return "stock/login"; 
    }
	@GetMapping("/stock/login")
	public String legacyLoginRedirect() {
		return "redirect:/login";
	}
	@GetMapping("/dashboard")
	public String dashboard() {
		return "redirect:/supplier/home";
	}
	@GetMapping("/supplier/home") 
	public String home(Model model, Principal principal) {
		model.addAttribute("username", principal.getName());
		return "supplier/home";
		}
	@GetMapping("/info")
	public String info() { 
		return "supplier/info";
		}
	@GetMapping("/supplier/info")
	public String legacyInfoRedirect() {
		return "redirect:/info";
	}
	@GetMapping("/expert")
	public String expert() { 
		return "supplier/AskExpert";
		}
	@GetMapping("/supplier/AskExpert")
	public String legacyExpertRedirect() {
		return "redirect:/expert";
	}
	@GetMapping({"/question"}) 
	public String submitQuestion() { 
		return "supplier/home";
		}
		@GetMapping("/invoice")
	public String invoice(Model model) {
		model.addAttribute("stocks", stockRepository.findAll());
		return "supplier/invoice";
		}

		@GetMapping("/supplier/invoice")
		public String legacyInvoiceRedirect() {
			return "redirect:/invoice";
		}

		@PostMapping("/invoice")
	public String createInvoice(@RequestParam Integer stockId,
			@RequestParam int quantity,
			@RequestParam(required = false) String customerName,
			@RequestParam(required = false) String customerContact,
			@RequestParam(required = false) String customerAddress,
			RedirectAttributes redirectAttributes) {
		try {
			Sale sale = pharmacyService.createSale(new SaleRequest(stockId, null, quantity,
				customerName, customerContact, customerAddress));
			redirectAttributes.addFlashAttribute("sale", sale);
		} catch (IllegalArgumentException exception) {
			redirectAttributes.addFlashAttribute("error", exception.getMessage());
		}
		return "redirect:/invoice";
	}

    @PostMapping("/question")
    public String submitQuestion(@RequestParam String question, @RequestParam String name, @RequestParam String email) {
    	String subject = "Expert Assistance Required: Inquiry from " + name;
    	String body = """
                      Dear Expert,
                      
                      I hope this message finds you well. My name is """ + name + " and I am reaching out to you with a question that I believe falls within your area of expertise.\n\n" +
    	              "Question:\n" + question + "\n\n" +
    	              "I would greatly appreciate it if you could take some time to look into this matter. Your expert opinion and advice would be invaluable to me.\n\n" +
    	              "Please feel free to reply to this email (" + email + ") at your earliest convenience.\n\n" +
    	              "Thank you in advance for your time and assistance.\n\n" +
    	              "Best regards,\n" + name;
        if (expertRecipient.isBlank()) {
            throw new IllegalStateException("Expert email is not configured");
        }
        homeService.sendEmail(expertRecipient, subject, body);
        return "redirect:/supplier/home";
    }
}
