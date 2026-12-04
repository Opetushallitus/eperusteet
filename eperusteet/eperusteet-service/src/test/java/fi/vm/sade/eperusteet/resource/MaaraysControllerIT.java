package fi.vm.sade.eperusteet.resource;

import fi.vm.sade.eperusteet.domain.Kieli;
import fi.vm.sade.eperusteet.domain.KoulutusTyyppi;
import fi.vm.sade.eperusteet.domain.maarays.MaaraysLiittyyTyyppi;
import fi.vm.sade.eperusteet.domain.maarays.MaaraysTila;
import fi.vm.sade.eperusteet.domain.maarays.MaaraysTyyppi;
import fi.vm.sade.eperusteet.dto.maarays.MaaraysAsiasanaDto;
import fi.vm.sade.eperusteet.dto.maarays.MaaraysDto;
import fi.vm.sade.eperusteet.dto.peruste.JulkaisuBaseDto;
import fi.vm.sade.eperusteet.dto.peruste.PerusteDto;
import fi.vm.sade.eperusteet.dto.perusteprojekti.PerusteprojektiDto;
import fi.vm.sade.eperusteet.dto.perusteprojekti.PerusteprojektiLuontiDto;
import fi.vm.sade.eperusteet.dto.util.LokalisoituTekstiDto;
import fi.vm.sade.eperusteet.repository.PerusteRepository;
import fi.vm.sade.eperusteet.service.JulkaisutService;
import fi.vm.sade.eperusteet.service.MaaraysService;
import fi.vm.sade.eperusteet.service.PerusteService;
import fi.vm.sade.eperusteet.service.PerusteprojektiService;
import fi.vm.sade.eperusteet.service.test.AbstractDockerIntegrationTest;
import fi.vm.sade.eperusteet.service.test.util.PerusteprojektiTestUtils;
import fi.vm.sade.eperusteet.service.test.util.TestUtils;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

@DirtiesContext
@ActiveProfiles(profiles = {"docker"})
@Transactional
@SpringBootTest
public class MaaraysControllerIT extends AbstractDockerIntegrationTest {

    @Autowired
    private MaaraysController maaraysController;

    @Autowired
    private PerusteService perusteService;

    @Autowired
    private PerusteRepository perusteRepository;

    @Autowired
    private PerusteprojektiService perusteprojektiService;

    @Autowired
    private JulkaisutService julkaisutService;

    @Autowired
    private MaaraysService maaraysService;

    @Autowired
    private PerusteprojektiTestUtils perusteprojektiTestUtils;

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("fi.vm.sade.eperusteet.salli_virheelliset", () -> "true");
    }

    @Test
    public void testMaaraysLoytyy() throws ExecutionException, InterruptedException {
        PerusteDto peruste1 = creatPerusteJaJulkaise("peruste1", perusteprojekti -> {
            perusteprojekti.setKoulutustyyppi(KoulutusTyyppi.ESIOPETUS.toString());
            perusteprojekti.setMaarays(MaaraysDto
                    .builder()
                            .nimi(LokalisoituTekstiDto.of(Kieli.FI, "peruste1"))
                            .tyyppi(MaaraysTyyppi.PERUSTE)
                            .tila(MaaraysTila.LUONNOS)
                            .liitteet(new HashMap<>())
                            .asiasanat(new HashMap<>() {{
                                put(Kieli.FI, new MaaraysAsiasanaDto());
                            }})
                            .liittyyTyyppi(MaaraysLiittyyTyyppi.EI_LIITY)
                            .kuvaus(LokalisoituTekstiDto.of(Kieli.FI, "kuvaus"))
                    .build());
        });

        Page<MaaraysDto> maaraysDtos = fetchMaarayksetById(null);
        assertThat(maaraysDtos).isNotNull();
        assertThat(maaraysDtos.getContent()).hasSize(1);
        assertThat(maaraysDtos.getContent().get(0).getPeruste().getId()).isEqualTo(peruste1.getId());

        assertThat(fetchMaarayksetById(maaraysDtos.getContent().get(0).getId()).getContent()).hasSize(1);
        assertThat(fetchMaarayksetById(1337L).getContent()).hasSize(0);

    }

    private Page<MaaraysDto> fetchMaarayksetById(Long id) {
        return fetchMaarayksetById(id, false, "peruste1");
    }

    @Test
    public void testEnsijulkaisussaKorvattuLuonnosPoistetaanYksityisena() throws ExecutionException, InterruptedException {
        PerusteDto peruste = creatPerusteJaJulkaise("muutosmaarays", projekti -> {
            projekti.setKoulutustyyppi(KoulutusTyyppi.ESIOPETUS.toString());
            projekti.setMaarays(MaaraysDto.builder()
                    .nimi(LokalisoituTekstiDto.of(Kieli.FI, "alkuperainen"))
                    .tyyppi(MaaraysTyyppi.PERUSTE)
                    .tila(MaaraysTila.LUONNOS)
                    .liittyyTyyppi(MaaraysLiittyyTyyppi.EI_LIITY)
                    .liitteet(new HashMap<>())
                    .asiasanat(Map.of(Kieli.FI, new MaaraysAsiasanaDto()))
                    .build());
        }, julkaisu -> {
            MaaraysDto alkuperainen = maaraysService.getPerusteenMaarays(julkaisu.getPeruste().getId());
            MaaraysDto muutosmaarays = MaaraysDto.builder()
                    .nimi(LokalisoituTekstiDto.of(Kieli.FI, "muutos"))
                    .tyyppi(MaaraysTyyppi.PERUSTE)
                    .tila(MaaraysTila.LUONNOS)
                    .liittyyTyyppi(MaaraysLiittyyTyyppi.MUUTTAA)
                    .peruste(alkuperainen.getPeruste())
                    .liitteet(new HashMap<>())
                    .asiasanat(Map.of(Kieli.FI, new MaaraysAsiasanaDto()))
                    .build();
            julkaisu.setMuutosmaarays(maaraysService.addMaarays(muutosmaarays));
        });

        assertThat(maaraysService.getPerusteenJulkaistutMuutosmaaraykset(peruste.getId())).hasSize(1);
        Page<MaaraysDto> poistetut = fetchMaarayksetById(null, true, "alkuperainen");
        assertThat(poistetut.getContent()).hasSize(1);
        Long poistettuId = poistetut.getContent().get(0).getId();
        assertThat(maaraysService.getMaarays(poistettuId).getTila()).isEqualTo(MaaraysTila.POISTETTU);

        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                "test", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));
        assertThat(maaraysService.getMaarays(poistettuId)).isNull();
    }

    private Page<MaaraysDto> fetchMaarayksetById(Long id, boolean poistettu, String nimi) {
        return  maaraysController.getMaaraykset(
                nimi,
                "fi",
                null,
                null,
                id,
                false,
                false,
                false,
                false,
                false,
                poistettu,
                0,
                10,
                "nimi",
                "ASC");
    }

    private PerusteDto creatPerusteJaJulkaise(String nimi, Consumer<PerusteprojektiLuontiDto> withPerusteprojekti) throws ExecutionException, InterruptedException {
        return creatPerusteJaJulkaise(nimi, withPerusteprojekti, julkaisu -> {});
    }

    private PerusteDto creatPerusteJaJulkaise(String nimi, Consumer<PerusteprojektiLuontiDto> withPerusteprojekti,
                                            Consumer<JulkaisuBaseDto> withJulkaisu) throws ExecutionException, InterruptedException {
        startNewTransaction();
        PerusteprojektiDto projektiDto = perusteprojektiTestUtils.createPerusteprojekti(withPerusteprojekti);
        PerusteDto peruste = perusteService.get(projektiDto.getPeruste().getIdLong());
        peruste.setVoimassaoloAlkaa(new Date(1496437200000L));
        peruste.setNimi(TestUtils.lt(nimi));
        peruste = perusteService.update(peruste.getId(), peruste);
        JulkaisuBaseDto julkaisu = createJulkaisu(peruste);
        withJulkaisu.accept(julkaisu);
        endTransaction();

        CompletableFuture<Void> asyncResult = julkaisutService.teeJulkaisu(perusteRepository.findOne(peruste.getId()).getPerusteprojekti().getId(), julkaisu);
        asyncResult.get();

        return peruste;
    }

    private JulkaisuBaseDto createJulkaisu(PerusteDto peruste) {
        JulkaisuBaseDto julkaisu = new JulkaisuBaseDto();
        julkaisu.setTiedote(LokalisoituTekstiDto.of(Kieli.FI, "Tiedote"));
        julkaisu.setJulkinenTiedote(LokalisoituTekstiDto.of(Kieli.FI, "JulkinenTiedote"));
        julkaisu.setLuoja("test");
        julkaisu.setLuotu(new Date());
        julkaisu.setPeruste(peruste);
        julkaisu.setJulkinen(false);
        return julkaisu;
    }
}
