package fi.vm.sade.eperusteet.service;

import fi.vm.sade.eperusteet.domain.Kieli;
import fi.vm.sade.eperusteet.domain.KoulutusTyyppi;
import fi.vm.sade.eperusteet.domain.JulkaistuPeruste;
import fi.vm.sade.eperusteet.domain.ProjektiTila;
import fi.vm.sade.eperusteet.domain.maarays.MaaraysLiiteTyyppi;
import fi.vm.sade.eperusteet.domain.maarays.MaaraysLiittyyTyyppi;
import fi.vm.sade.eperusteet.domain.maarays.MaaraysTila;
import fi.vm.sade.eperusteet.domain.maarays.MaaraysTyyppi;
import fi.vm.sade.eperusteet.dto.maarays.MaaraysAsiasanaDto;
import fi.vm.sade.eperusteet.dto.maarays.MaaraysDto;
import fi.vm.sade.eperusteet.dto.maarays.MaaraysKevytDto;
import fi.vm.sade.eperusteet.dto.maarays.MaaraysKieliLiitteetDto;
import fi.vm.sade.eperusteet.dto.maarays.MaaraysLiiteDto;
import fi.vm.sade.eperusteet.dto.maarays.MaaraysQueryDto;
import fi.vm.sade.eperusteet.dto.util.LokalisoituTekstiDto;
import fi.vm.sade.eperusteet.repository.JulkaisutRepository;
import fi.vm.sade.eperusteet.repository.MaaraysRepository;
import fi.vm.sade.eperusteet.service.exception.BusinessRuleViolationException;
import fi.vm.sade.eperusteet.service.mapping.Dto;
import fi.vm.sade.eperusteet.service.mapping.DtoMapper;
import fi.vm.sade.eperusteet.service.test.AbstractIntegrationTest;
import org.joda.time.DateTime;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.persistence.EntityManager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Transactional
@DirtiesContext
public class MaarayServiceIT extends AbstractIntegrationTest {

    @Autowired
    private MaaraysService maaraysService;

    @Autowired
    private PerusteprojektiService perusteprojektiService;

    @Autowired
    private MaaraysRepository maaraysRepository;

    @Autowired
    private JulkaisutRepository julkaisutRepository;

    @Autowired
    private EntityManager em;

    @Dto
    @Autowired
    private DtoMapper dtoMapper;

    @Test
    public void testAdd() {
        MaaraysDto maaraysDto = maaraysService.addMaarays(createDto().build());
        assertThat(maaraysDto).isNotNull();
        assertThat(maaraysDto.getId()).isNotNull();
    }

    @Test
    public void testFetch() {
        maaraysService.addMaarays(createDto().build());
        maaraysService.addMaarays(createDto()
                .nimi(LokalisoituTekstiDto.of("nimi"))
                .diaarinumero("diaari")
                .tila(MaaraysTila.LUONNOS)
                .tyyppi(MaaraysTyyppi.AMMATILLINEN_MUU)
                .koulutustyypit(Arrays.asList(KoulutusTyyppi.TUTKINTOONVALMENTAVA.toString(), KoulutusTyyppi.PERUSOPETUS.toString()))
                .voimassaoloAlkaa(DateTime.now().minusDays(5).toDate())
                .maarayspvm(new Date())
                .build());
        maaraysService.addMaarays(createDto()
                .nimi(LokalisoituTekstiDto.of("nimi"))
                .diaarinumero("diaari")
                .tila(MaaraysTila.LUONNOS)
                .tyyppi(MaaraysTyyppi.OPETUSHALLITUKSEN_MUU)
                .koulutustyypit(Arrays.asList(KoulutusTyyppi.TUTKINTOONVALMENTAVA.toString()))
                .voimassaoloAlkaa(DateTime.now().plusDays(5).toDate())
                .maarayspvm(new Date())
                .build());
        maaraysService.addMaarays(createDto()
                .nimi(LokalisoituTekstiDto.of("nimi"))
                .diaarinumero("diaari")
                .tila(MaaraysTila.LUONNOS)
                .tyyppi(MaaraysTyyppi.OPETUSHALLITUKSEN_MUU)
                .koulutustyypit(Arrays.asList(KoulutusTyyppi.ESIOPETUS.toString()))
                .voimassaoloAlkaa(DateTime.now().minusDays(6).toDate())
                .maarayspvm(new Date())
                .build());
        maaraysService.addMaarays(createDto()
                .nimi(LokalisoituTekstiDto.of("nimi"))
                .diaarinumero("diaari")
                .tila(MaaraysTila.LUONNOS)
                .tyyppi(MaaraysTyyppi.OPETUSHALLITUKSEN_MUU)
                .koulutustyypit(Arrays.asList(KoulutusTyyppi.ESIOPETUS.toString()))
                .voimassaoloAlkaa(DateTime.now().minusDays(6).toDate())
                .voimassaoloLoppuu(DateTime.now().minusDays(5).toDate())
                .maarayspvm(new Date())
                .tila(MaaraysTila.JULKAISTU)
                .build());
        assertThat(maaraysService.getMaaraykset(new MaaraysQueryDto()).getContent()).hasSize(5);
        assertThat(maaraysService.getMaaraykset(createQuery()
                .tyyppi(MaaraysTyyppi.OPETUSHALLITUKSEN_MUU)
                .build()).getContent())
                .hasSize(3);
        assertThat(maaraysService.getMaaraykset(createQuery()
                .tyyppi(MaaraysTyyppi.OPETUSHALLITUKSEN_MUU)
                .koulutustyypit(List.of(KoulutusTyyppi.ESIOPETUS.toString(), KoulutusTyyppi.ESIOPETUS.toString()))
                .build()).getContent())
                .hasSize(2);
        assertThat(maaraysService.getMaaraykset(createQuery()
                .tyyppi(MaaraysTyyppi.OPETUSHALLITUKSEN_MUU)
                .koulutustyypit(List.of(KoulutusTyyppi.ESIOPETUS.toString()))
                .paattynyt(true)
                .luonnos(false)
                .julkaistu(true)
                .build()).getContent())
                .hasSize(1);

        assertThat(maaraysService.getMaaraykset(createQuery()
                .tyyppi(MaaraysTyyppi.OPETUSHALLITUKSEN_MUU)
                .koulutustyypit(List.of(KoulutusTyyppi.ESIOPETUS.toString()))
                .paattynyt(true)
                .luonnos(true)
                .julkaistu(false)
                .build()).getContent())
                .hasSize(0);

        assertThat(maaraysService.getMaaraykset(createQuery()
                .tyyppi(MaaraysTyyppi.OPETUSHALLITUKSEN_MUU)
                .koulutustyypit(List.of(KoulutusTyyppi.ESIOPETUS.toString()))
                .paattynyt(true)
                .luonnos(true)
                .julkaistu(true)
                .build()).getContent())
                .hasSize(1);

        assertThat(maaraysService.getMaarayksienKoulutustyypit())
                .containsExactlyInAnyOrder(KoulutusTyyppi.TUTKINTOONVALMENTAVA.toString(), KoulutusTyyppi.PERUSOPETUS.toString(), KoulutusTyyppi.ESIOPETUS.toString());
    }

    @Test
    public void testAllAsiasanat() {
        MaaraysDto maarays = maaraysService.addMaarays(
                createDto()
                        .asiasanat(Map.of(
                                Kieli.FI, MaaraysAsiasanaDto.builder().asiasana(Arrays.asList("sana1", "sana2")).build(),
                                Kieli.SV, MaaraysAsiasanaDto.builder().asiasana(Arrays.asList("sverige")).build()))
                        .build());

        Map<Kieli, List<String>> asiasanat = maaraysService.getAsiasanat();
        assertThat(asiasanat.keySet()).contains(Kieli.FI, Kieli.SV);
        assertThat(asiasanat.get(Kieli.FI)).containsExactlyInAnyOrder("sana1", "sana2");
        assertThat(asiasanat.get(Kieli.SV)).containsExactlyInAnyOrder("sverige");

        assertThat(maaraysService.getMaaraykset(createQuery()
                .nimi("sana1")
                .build()).getContent())
                .hasSize(1);
        assertThat(maaraysService.getMaaraykset(createQuery()
                .nimi("sana3")
                .build()).getContent())
                .hasSize(0);

        assertThat(maaraysService.getMaaraykset(createQuery()
                .nimi("sverige")
                .kieli(Kieli.SV)
                .build()).getContent())
                .hasSize(1);
        assertThat(maaraysService.getMaaraykset(createQuery()
                .nimi("sana1")
                .kieli(Kieli.SV)
                .build()).getContent())
                .hasSize(0);

        maaraysService.deleteMaarays(maarays.getId(), null);
        assertThat(maaraysService.getAsiasanat()).isEmpty();
    }

    @Test
    public void testJarjestys() {
        maaraysService.addMaarays(createDto()
                .nimi(LokalisoituTekstiDto.of("nimi1"))
                .voimassaoloAlkaa(DateTime.now().toDate())
                .build());

        maaraysService.addMaarays(createDto()
                .nimi(LokalisoituTekstiDto.of("nimi-2"))
                .voimassaoloAlkaa(DateTime.now().minusDays(2).toDate())
                .build());

        maaraysService.addMaarays(createDto()
                .nimi(LokalisoituTekstiDto.of("nimi3"))
                .voimassaoloAlkaa(DateTime.now().plusDays(1).toDate())
                .build());

        List<MaaraysDto> maaraykset = maaraysService.getMaaraykset(createQuery()
                        .jarjestys(Sort.Direction.DESC)
                        .jarjestysTapa("voimassaoloAlkaa")
                .build()).getContent();

        assertThat(maaraykset.get(0).getNimi().get(Kieli.FI)).isEqualTo("nimi3");
        assertThat(maaraykset.get(1).getNimi().get(Kieli.FI)).isEqualTo("nimi1");
        assertThat(maaraykset.get(2).getNimi().get(Kieli.FI)).isEqualTo("nimi-2");
    }

    @Test
    public void testKorvaavatMuuttavatMaaraykset() {
        MaaraysDto maarayskorvaava = maaraysService.addMaarays(createDto().build());
        MaaraysDto maaraysmuuttava = maaraysService.addMaarays(createDto().build());
        MaaraysDto maarays = maaraysService.addMaarays(createDto().build());

        maarayskorvaava.setKorvattavatMaaraykset(Collections.singletonList(dtoMapper.map(maarays, MaaraysKevytDto.class)));
        maaraysmuuttava.setMuutettavatMaaraykset(Collections.singletonList(dtoMapper.map(maarays, MaaraysKevytDto.class)));
        maarayskorvaava = maaraysService.updateMaarays(maarayskorvaava);
        maaraysmuuttava = maaraysService.updateMaarays(maaraysmuuttava);

        assertThat(maarayskorvaava.getKorvattavatMaaraykset().get(0).getId()).isEqualTo(maarays.getId());
        assertThat(maaraysmuuttava.getMuutettavatMaaraykset().get(0).getId()).isEqualTo(maarays.getId());

        maarays = maaraysService.getMaarays(maarays.getId());
        assertThat(maarays.getKorvaavatMaaraykset().get(0).getId()).isEqualTo(maarayskorvaava.getId());
        assertThat(maarays.getMuuttavatMaaraykset().get(0).getId()).isEqualTo(maaraysmuuttava.getId());
    }

    @Test
    public void testPoistoSailyttaaLiitteetJaViittaukset() throws Exception {
        MaaraysLiiteDto liite = MaaraysLiiteDto.builder()
                .nimi(LokalisoituTekstiDto.of("liite"))
                .tiedostonimi("maarays.pdf")
                .tyyppi(MaaraysLiiteTyyppi.MAARAYSDOKUMENTTI)
                .fileB64("dGVzdA==")
                .build();
        MaaraysDto maarays = maaraysService.addMaarays(createDto()
                .tila(MaaraysTila.JULKAISTU)
                .liitteet(Map.of(Kieli.FI, new MaaraysKieliLiitteetDto(null, List.of(liite))))
                .build());
        UUID liiteId = maarays.getLiitteet().get(Kieli.FI).getLiitteet().get(0).getId();
        MaaraysDto korvaava = maaraysService.addMaarays(createDto()
                .korvattavatMaaraykset(List.of(dtoMapper.map(maarays, MaaraysKevytDto.class)))
                .build());

        maaraysService.deleteMaarays(maarays.getId(), null);
        em.flush();
        em.clear();

        MaaraysDto poistettu = maaraysService.getMaarays(maarays.getId());
        assertThat(poistettu.getTila()).isEqualTo(MaaraysTila.POISTETTU);
        assertThat(poistettu.getLiitteet().get(Kieli.FI).getLiitteet())
                .extracting(MaaraysLiiteDto::getId).containsExactly(liiteId);
        ByteArrayOutputStream liiteSisalto = new ByteArrayOutputStream();
        maaraysService.exportLiite(liiteId, liiteSisalto);
        assertThat(liiteSisalto.toString(StandardCharsets.UTF_8)).isEqualTo("test");
        assertThat(maaraysService.getMaarays(korvaava.getId()).getKorvattavatMaaraykset())
                .extracting(MaaraysKevytDto::getId).containsExactly(maarays.getId());
        assertThat(maaraysService.getMaaraykset(new MaaraysQueryDto()).getContent())
                .extracting(MaaraysDto::getId).containsExactly(korvaava.getId());
        assertThat(maaraysService.getMaaraykset(MaaraysKevytDto.class))
                .extracting(MaaraysKevytDto::getId).containsExactly(korvaava.getId());
    }

    @Test
    public void testPoistettujenHakuJaLuonnostenJulkisuus() {
        MaaraysDto julkaistu = maaraysService.addMaarays(createDto()
                .tila(MaaraysTila.JULKAISTU)
                .voimassaoloAlkaa(DateTime.now().minusDays(1).toDate()).build());
        maaraysService.addMaarays(createDto().build());
        MaaraysDto poistettuJulkaistu = maaraysService.addMaarays(createDto()
                .tila(MaaraysTila.JULKAISTU)
                .voimassaoloAlkaa(DateTime.now().plusDays(5).toDate()).build());
        MaaraysDto poistettuLuonnos = maaraysService.addMaarays(createDto().build());
        maaraysService.deleteMaarays(poistettuJulkaistu.getId(), null);
        maaraysService.deleteMaarays(poistettuLuonnos.getId(), null);

        assertThat(maaraysService.getMaaraykset(createQuery().build()).getContent()).hasSize(2);
        assertThat(maaraysService.getMaaraykset(createQuery().poistettu(true).build()).getContent()).hasSize(2);
        assertThat(maaraysService.getMaaraykset(createQuery().poistettu(true).julkaistu(true).build()).getContent()).hasSize(3);
        assertThat(maaraysService.getMaaraykset(createQuery().poistettu(true).luonnos(true).julkaistu(true).build()).getContent()).hasSize(4);

        maaraysService.updateMaarays(maaraysService.getMaarays(poistettuJulkaistu.getId()));
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                "test", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

        assertThat(maaraysService.getMaaraykset(createQuery().build()).getContent())
                .extracting(MaaraysDto::getId).containsExactly(julkaistu.getId());
        assertThat(maaraysService.getMaaraykset(createQuery().poistettu(true).luonnos(true).build()).getContent())
                .extracting(MaaraysDto::getId).containsExactlyInAnyOrder(julkaistu.getId(), poistettuJulkaistu.getId());
        assertThat(maaraysService.getMaarays(poistettuJulkaistu.getId())).isNotNull();
        assertThat(maaraysService.getMaarays(poistettuLuonnos.getId())).isNull();
    }

    @Test
    public void testPerusteenArkistointiJaPalautus() {
        var projekti = ppTestUtils.createPerusteprojekti(dto ->
                dto.setMaarays(createDto().tila(MaaraysTila.JULKAISTU).build()));
        Long perusteId = projekti.getPeruste().getIdLong();
        MaaraysDto maarays = maaraysService.getPerusteenMaarays(perusteId);
        MaaraysDto muutosmaarays = maaraysService.addMaarays(createDto()
                .peruste(maarays.getPeruste())
                .liittyyTyyppi(MaaraysLiittyyTyyppi.MUUTTAA)
                .tila(MaaraysTila.JULKAISTU).build());
        MaaraysDto muutosmaaraysLuonnos = maaraysService.addMaarays(createDto()
                .peruste(maarays.getPeruste())
                .liittyyTyyppi(MaaraysLiittyyTyyppi.MUUTTAA).build());

        assertThat(perusteprojektiService.updateTila(projekti.getId(), ProjektiTila.POISTETTU, null).isVaihtoOk()).isTrue();
        assertThat(maaraysService.getMaarays(maarays.getId()).getTila()).isEqualTo(MaaraysTila.POISTETTU);
        assertThat(maaraysService.getMaarays(muutosmaarays.getId()).getTila()).isEqualTo(MaaraysTila.POISTETTU);
        assertThat(maaraysService.getMaarays(muutosmaaraysLuonnos.getId()).getTila()).isEqualTo(MaaraysTila.LUONNOS);

        assertThat(perusteprojektiService.updateTila(projekti.getId(), ProjektiTila.LAADINTA, null).isVaihtoOk()).isTrue();
        assertThat(maaraysService.getMaarays(maarays.getId()).getTila()).isEqualTo(MaaraysTila.JULKAISTU);
        assertThat(maaraysService.getMaarays(muutosmaarays.getId()).getTila()).isEqualTo(MaaraysTila.JULKAISTU);
        assertThat(maaraysService.getMaarays(muutosmaaraysLuonnos.getId()).getTila()).isEqualTo(MaaraysTila.LUONNOS);
    }

    @Test
    public void testJulkaisunMuutosmaaraystaEiVoiPoistaa() {
        MaaraysDto maarays = maaraysService.addMaarays(createDto().tila(MaaraysTila.JULKAISTU).build());
        JulkaistuPeruste julkaisu = new JulkaistuPeruste();
        julkaisu.setPeruste(ppTestUtils.createPeruste());
        julkaisu.setJulkinen(true);
        julkaisu.setMuutosmaarays(maaraysRepository.findById(maarays.getId()).orElseThrow());
        julkaisutRepository.saveAndFlush(julkaisu);

        assertThatThrownBy(() -> maaraysService.deleteMaarays(maarays.getId(), null))
                .isInstanceOf(BusinessRuleViolationException.class);
        assertThat(maaraysService.getMaarays(maarays.getId()).getTila()).isEqualTo(MaaraysTila.JULKAISTU);
    }

    private MaaraysDto.MaaraysDtoBuilder createDto() {
        return MaaraysDto.builder()
                .nimi(LokalisoituTekstiDto.of(Map.of(Kieli.FI, "nimi", Kieli.SV, "nimi")))
                .diaarinumero("diaari")
                .tila(MaaraysTila.LUONNOS)
                .liittyyTyyppi(MaaraysLiittyyTyyppi.EI_LIITY)
                .tyyppi(MaaraysTyyppi.AMMATILLINEN_MUU)
                .koulutustyypit(Arrays.asList(KoulutusTyyppi.TUTKINTOONVALMENTAVA.toString()))
                .voimassaoloAlkaa(new Date())
                .maarayspvm(new Date())
                .liitteet(Map.of(Kieli.FI, new MaaraysKieliLiitteetDto()))
                .asiasanat(Map.of(Kieli.FI, new MaaraysAsiasanaDto()));
    }

    private MaaraysQueryDto.MaaraysQueryDtoBuilder createQuery() {
        return MaaraysQueryDto.builder()
                .kieli(Kieli.FI)
                .jarjestysTapa("nimi")
                .jarjestys(Sort.Direction.ASC)
                .sivu(0)
                .sivukoko(10);
    }
}
