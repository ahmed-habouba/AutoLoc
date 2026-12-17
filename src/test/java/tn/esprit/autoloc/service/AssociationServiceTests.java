package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssociationServiceTests {

    @Mock
    private IEmployeRepository employeRepository;

    @Mock
    private IAgenceRepository agenceRepository;

    @Mock
    private IVehiculeRepository vehiculeRepository;

    @Mock
    private IEquipementRepository equipementRepository;

    @InjectMocks
    private EmployeServiceImpl employeService;

    @InjectMocks
    private VehiculeServiceImpl vehiculeService;

    @Test
    void affecterEmployeAssignsExistingAgencyAndSaves() {
        Employe employe = new Employe();
        Agence agence = new Agence();
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence));
        when(employeRepository.save(employe)).thenReturn(employe);

        Employe result = employeService.affecterEmploye(1L, 2L);

        assertSame(agence, result.getAgence());
        verify(employeRepository).save(employe);
    }

    @Test
    void desaffecterEmployeClearsAgencyAndSaves() {
        Employe employe = new Employe();
        employe.setAgence(new Agence());
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));
        when(employeRepository.save(employe)).thenReturn(employe);

        Employe result = employeService.desaffecterEmploye(1L);

        assertNull(result.getAgence());
        verify(employeRepository).save(employe);
    }

    @Test
    void affecterEmployeThrowsNotFoundWhenAgencyDoesNotExist() {
        when(employeRepository.findById(1L)).thenReturn(Optional.of(new Employe()));
        when(agenceRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeService.affecterEmploye(1L, 2L));
    }

    @Test
    void affecterVehiculeAssignsExistingAgencyAndSaves() {
        Vehicule vehicule = new Vehicule();
        Agence agence = new Agence();
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence));
        when(vehiculeRepository.save(vehicule)).thenReturn(vehicule);

        Vehicule result = vehiculeService.affecterVehicule(1L, 2L);

        assertSame(agence, result.getAgence());
        verify(vehiculeRepository).save(vehicule);
    }

    @Test
    void affecterEquipementDoesNotDuplicateExistingAssociation() {
        Equipement alreadyAssigned = new Equipement();
        alreadyAssigned.setIdEquipement(2L);
        Vehicule vehicule = new Vehicule();
        vehicule.setEquipements(new HashSet<>());
        vehicule.getEquipements().add(alreadyAssigned);
        Equipement loadedAgain = new Equipement();
        loadedAgain.setIdEquipement(2L);

        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(2L)).thenReturn(Optional.of(loadedAgain));
        when(vehiculeRepository.save(vehicule)).thenReturn(vehicule);

        Vehicule result = vehiculeService.affecterEquipement(1L, 2L);

        assertEquals(1, result.getEquipements().size());
        verify(vehiculeRepository).save(vehicule);
    }

    @Test
    void desaffecterEquipementRemovesExistingAssociationAndSaves() {
        Equipement assigned = new Equipement();
        assigned.setIdEquipement(2L);
        Vehicule vehicule = new Vehicule();
        vehicule.setEquipements(new HashSet<>());
        vehicule.getEquipements().add(assigned);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(2L)).thenReturn(Optional.of(new Equipement()));
        when(vehiculeRepository.save(vehicule)).thenReturn(vehicule);

        Vehicule result = vehiculeService.desaffecterEquipement(1L, 2L);

        assertEquals(0, result.getEquipements().size());
        verify(vehiculeRepository).save(vehicule);
    }
}
