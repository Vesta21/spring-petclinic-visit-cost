package org.springframework.samples.petclinic.owner;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.samples.petclinic.owner.ServiceCatalog;
import org.springframework.samples.petclinic.owner.ServiceCatalogRepository;
import org.springframework.samples.petclinic.owner.Visit;
import org.springframework.samples.petclinic.owner.VisitCostCalculator;
import org.springframework.samples.petclinic.owner.VisitServiceItem;
import org.springframework.samples.petclinic.owner.VisitServiceItemRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class VisitController {

	private final OwnerRepository owners;

	private final ServiceCatalogRepository serviceCatalogRepository;

	private final VisitServiceItemRepository visitServiceItemRepository;

	private final VisitCostCalculator visitCostCalculator;

	public VisitController(OwnerRepository owners,
						   ServiceCatalogRepository serviceCatalogRepository,
						   VisitServiceItemRepository visitServiceItemRepository,
						   VisitCostCalculator visitCostCalculator) {
		this.owners = owners;
		this.serviceCatalogRepository = serviceCatalogRepository;
		this.visitServiceItemRepository = visitServiceItemRepository;
		this.visitCostCalculator = visitCostCalculator;
	}

	@InitBinder("visit")
	public void initVisitBinder(WebDataBinder dataBinder) {
		dataBinder.setDisallowedFields("id");
	}

	@ModelAttribute("services")
	public List<ServiceCatalog> populateServices() {
		return this.serviceCatalogRepository.findAll();
	}

	@GetMapping("/owners/{ownerId}/pets/{petId}/visits/new")
	public String initNewVisitForm(@PathVariable Integer ownerId,
								   @PathVariable Integer petId,
								   Model model) {
		Owner owner = this.owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found"));
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new IllegalArgumentException("Pet not found");
		}
		model.addAttribute("owner", owner);
		model.addAttribute("pet", pet);
		model.addAttribute("visit", new Visit());
		return "pets/createOrUpdateVisitForm";
	}

	@PostMapping("/owners/{ownerId}/pets/{petId}/visits/new")
	public String processNewVisitForm(@PathVariable Integer ownerId,
									  @PathVariable Integer petId,
									  @ModelAttribute("visit") Visit visit,
									  @RequestParam(required = false) Integer serviceId,
									  @RequestParam(defaultValue = "1") int quantity,
									  BindingResult result,
									  RedirectAttributes redirectAttributes) {

		Owner owner = this.owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found"));
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new IllegalArgumentException("Pet not found");
		}

		if (visit.getDate() == null) {
			visit.setDate(LocalDate.now());
		}

		if (serviceId == null) {
			redirectAttributes.addFlashAttribute("error", "Выберите услугу");
			return "redirect:/owners/" + ownerId + "/pets/" + petId + "/visits/new";
		}

		ServiceCatalog service = this.serviceCatalogRepository.findById(serviceId)
			.orElseThrow(() -> new IllegalArgumentException("Service not found"));

		if (service.getPrice() == null || service.getPrice().compareTo(BigDecimal.ZERO) < 0) {
			redirectAttributes.addFlashAttribute("error", "Цена услуги не может быть отрицательной");
			return "redirect:/owners/" + ownerId + "/pets/" + petId + "/visits/new";
		}

		if (quantity <= 0) {
			redirectAttributes.addFlashAttribute("error", "Количество должно быть положительным");
			return "redirect:/owners/" + ownerId + "/pets/" + petId + "/visits/new";
		}

		VisitServiceItem item = new VisitServiceItem();
		item.setService(service);
		item.setQuantity(quantity);
		item.setPriceAtBooking(service.getPrice());

		visit.getServiceItems().add(item);
		item.setVisit(visit);

		pet.addVisit(visit);
		this.owners.save(owner);

		BigDecimal total = this.visitCostCalculator.calculateTotal(visit.getServiceItems());
		redirectAttributes.addFlashAttribute("message", "Посещение добавлено. Итого: " + total);

		return "redirect:/owners/" + ownerId;
	}

	@PostMapping("/owners/{ownerId}/pets/{petId}/visits/{visitId}/services")
	public String addServiceToVisit(@PathVariable Integer ownerId,
									@PathVariable Integer petId,
									@PathVariable Integer visitId,
									@RequestParam int serviceId,
									@RequestParam(defaultValue = "1") int quantity,
									RedirectAttributes redirectAttributes) {

		Owner owner = this.owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found"));
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new IllegalArgumentException("Pet not found");
		}
		Visit visit = pet.getVisits().stream()
			.filter(v -> v.getId() != null && v.getId().equals(visitId))
			.findFirst()
			.orElseThrow(() -> new IllegalArgumentException("Visit not found"));

		ServiceCatalog service = this.serviceCatalogRepository.findById(serviceId)
			.orElseThrow(() -> new IllegalArgumentException("Service not found"));

		if (service.getPrice() == null || service.getPrice().compareTo(BigDecimal.ZERO) < 0) {
			redirectAttributes.addFlashAttribute("error", "Цена услуги не может быть отрицательной");
			return "redirect:/owners/" + ownerId;
		}
		if (quantity <= 0) {
			redirectAttributes.addFlashAttribute("error", "Количество должно быть положительным");
			return "redirect:/owners/" + ownerId;
		}

		VisitServiceItem item = new VisitServiceItem();
		item.setVisit(visit);
		item.setService(service);
		item.setQuantity(quantity);
		item.setPriceAtBooking(service.getPrice());
		this.visitServiceItemRepository.save(item);

		redirectAttributes.addFlashAttribute("message", "Услуга добавлена");
		return "redirect:/owners/" + ownerId;
	}

}
