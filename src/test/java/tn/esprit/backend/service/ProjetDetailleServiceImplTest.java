package tn.esprit.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl projetDetailleService;

    ProjetDetaille pd;

    @BeforeEach
    void setUp() {
        pd = new ProjetDetaille();
        pd.setId(1L);
        pd.setDescription("Application web");
        pd.setTechnologie("Spring Boot");
        pd.setCoutProvisoire(5000.0);
        pd.setDateDebut(LocalDate.of(2026, 12, 1));
    }

    @Test
    void testAddProjetDetaille() {
        when(projetDetailleRepository.save(pd)).thenReturn(pd);
        assertEquals("Spring Boot", projetDetailleService.addProjetDetaille(pd).getTechnologie());
        verify(projetDetailleRepository).save(pd);
    }

    @Test
    void testUpdateProjetDetaille() {
        pd.setCoutProvisoire(8000.0);
        when(projetDetailleRepository.save(pd)).thenReturn(pd);
        assertEquals(8000.0, projetDetailleService.updateProjetDetaille(pd).getCoutProvisoire());
    }

    @Test
    void testDeleteProjetDetaille() {
        projetDetailleService.deleteProjetDetaille(1L);
        verify(projetDetailleRepository).deleteById(1L);
    }

    @Test
    void testGetProjetDetailleById_found() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(pd));
        assertEquals(1L, projetDetailleService.getProjetDetailleById(1L).getId());
    }

    @Test
    void testGetProjetDetailleById_notFound() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(projetDetailleService.getProjetDetailleById(99L));
    }

    @Test
    void testGetAllProjetsDetailles() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(pd));
        assertEquals(1, projetDetailleService.getAllProjetsDetailles().size());
    }

    @Test
    void testGetProjetDetaillesByProjet() {
        when(projetDetailleRepository.findByProjetId(3L)).thenReturn(List.of(pd));
        assertEquals(1, projetDetailleService.getProjetDetaillesByProjet(3L).size());
        verify(projetDetailleRepository).findByProjetId(3L);
    }

    @Test
    void testAssignProjetDetailleToProjet() {
        Projet projet = new Projet();
        projet.setId(3L);
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(pd));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(pd)).thenReturn(pd);

        ProjetDetaille result = projetDetailleService.assignProjetDetailleToProjet(1L, 3L);

        assertEquals(3L, result.getProjet().getId());
    }
}
