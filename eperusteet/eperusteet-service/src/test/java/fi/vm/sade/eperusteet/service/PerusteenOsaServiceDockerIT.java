package fi.vm.sade.eperusteet.service;

import fi.vm.sade.eperusteet.domain.Kieli;
import fi.vm.sade.eperusteet.domain.KoulutusTyyppi;
import fi.vm.sade.eperusteet.domain.PerusteTyyppi;
import fi.vm.sade.eperusteet.domain.PerusteenOsaViite;
import fi.vm.sade.eperusteet.domain.Perusteprojekti;
import fi.vm.sade.eperusteet.domain.ProjektiTila;
import fi.vm.sade.eperusteet.domain.tuva.KoulutuksenOsaTavoiteRyhma;
import fi.vm.sade.eperusteet.dto.peruste.PerusteDto;
import fi.vm.sade.eperusteet.dto.peruste.PerusteenOsaViiteDto;
import fi.vm.sade.eperusteet.dto.peruste.TekstiKappaleDto;
import fi.vm.sade.eperusteet.dto.perusteprojekti.PerusteprojektiDto;
import fi.vm.sade.eperusteet.dto.tuva.KoulutuksenOsaDto;
import fi.vm.sade.eperusteet.dto.tuva.KoulutuksenOsaTavoiteRyhmaDto;
import fi.vm.sade.eperusteet.dto.util.LokalisoituTekstiDto;
import fi.vm.sade.eperusteet.dto.util.UpdateDto;
import fi.vm.sade.eperusteet.repository.PerusteRepository;
import fi.vm.sade.eperusteet.repository.PerusteenOsaViiteRepository;
import fi.vm.sade.eperusteet.repository.PerusteprojektiRepository;
import fi.vm.sade.eperusteet.service.test.AbstractDockerIntegrationTest;
import fi.vm.sade.eperusteet.service.test.util.PerusteprojektiTestUtils;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

@DirtiesContext
@ActiveProfiles(profiles = {"docker"})
@Transactional
@SpringBootTest
public class PerusteenOsaServiceDockerIT extends AbstractDockerIntegrationTest {

    @Autowired
    private PerusteenOsaService perusteenOsaService;

    @Autowired
    public PerusteprojektiTestUtils ppTestUtils;

    @Autowired
    private PerusteService perusteService;

    @Autowired
    private PerusteenOsaViiteService perusteenOsaViiteService;

    @Autowired
    private PerusteenOsaViiteRepository perusteenOsaViiteRepository;

    @Autowired
    private PerusteprojektiRepository perusteprojektiRepository;

    @Autowired
    private PerusteRepository perusteRepository;

    @PersistenceContext
    private EntityManager em;

    @Test
    public void testTelmaTavoiteryhmienJarjestaminenJaPoisto() {
        PerusteprojektiDto projekti = ppTestUtils.createPerusteprojekti(ppl ->
                ppl.setKoulutustyyppi(KoulutusTyyppi.TELMA_VALMENTAVA.toString()));
        PerusteDto peruste = ppTestUtils.initPeruste(projekti.getPeruste().getIdLong());
        PerusteenOsaViiteDto.Matala viite = perusteService.addSisaltoUUSI(
                peruste.getId(), null, new PerusteenOsaViiteDto.Matala(new KoulutuksenOsaDto()));
        KoulutuksenOsaDto osa = (KoulutuksenOsaDto) perusteenOsaService.get(viite.getPerusteenOsa().getId());
        perusteenOsaService.lock(osa.getId());

        KoulutuksenOsaTavoiteRyhmaDto ensimmainen = new KoulutuksenOsaTavoiteRyhmaDto();
        ensimmainen.setOtsikko(LokalisoituTekstiDto.of("Ensimmäinen"));
        ensimmainen.setTavoitteet(List.of(LokalisoituTekstiDto.of("Tavoite 1")));
        KoulutuksenOsaTavoiteRyhmaDto toinen = new KoulutuksenOsaTavoiteRyhmaDto();
        toinen.setOtsikko(LokalisoituTekstiDto.of("Toinen"));
        toinen.setTavoitteet(List.of(LokalisoituTekstiDto.of("Tavoite 2")));
        osa.setTavoitteet(List.of(LokalisoituTekstiDto.of("Alku")));
        osa.setTavoiteryhmat(List.of(ensimmainen, toinen));
        perusteenOsaService.update(osa);
        em.flush();
        em.clear();

        osa = (KoulutuksenOsaDto) perusteenOsaService.get(osa.getId());
        ensimmainen = osa.getTavoiteryhmat().get(0);
        toinen = osa.getTavoiteryhmat().get(1);
        Long ensimmaisenId = ensimmainen.getId();
        Long toisenId = toinen.getId();
        toinen.setTavoitteet(List.of(osa.getTavoitteet().get(0), toinen.getTavoitteet().get(0)));
        osa.setTavoitteet(List.of());
        osa.setTavoiteryhmat(List.of(toinen, ensimmainen));
        perusteenOsaService.update(osa);
        em.flush();
        em.clear();

        osa = (KoulutuksenOsaDto) perusteenOsaService.get(osa.getId());
        assertThat(osa.getTavoiteryhmat()).extracting(KoulutuksenOsaTavoiteRyhmaDto::getId)
                .containsExactly(toisenId, ensimmaisenId);
        assertThat(osa.getTavoiteryhmat().get(0).getOtsikko().get(Kieli.FI)).isEqualTo("Toinen");
        toinen = osa.getTavoiteryhmat().get(0);
        ensimmainen = osa.getTavoiteryhmat().get(1);
        ensimmainen.setTavoitteet(List.of(toinen.getTavoitteet().get(0), toinen.getTavoitteet().get(1), ensimmainen.getTavoitteet().get(0)));
        osa.setTavoiteryhmat(List.of(ensimmainen));
        perusteenOsaService.update(osa);
        em.flush();
        em.clear();

        osa = (KoulutuksenOsaDto) perusteenOsaService.get(osa.getId());
        assertThat(osa.getTavoiteryhmat()).extracting(KoulutuksenOsaTavoiteRyhmaDto::getId)
                .containsExactly(ensimmaisenId);
        assertThat(em.find(KoulutuksenOsaTavoiteRyhma.class, toisenId)).isNull();
        assertThat(osa.getTavoiteryhmat().get(0).getTavoitteet())
                .extracting(tavoite -> tavoite.get(Kieli.FI)).containsExactly("Alku", "Tavoite 2", "Tavoite 1");
        osa.setTavoitteet(osa.getTavoiteryhmat().get(0).getTavoitteet());
        osa.setTavoiteryhmat(List.of());
        perusteenOsaService.update(osa);
        em.flush();
        em.clear();
        osa = (KoulutuksenOsaDto) perusteenOsaService.get(osa.getId());
        assertThat(osa.getTavoitteet()).extracting(tavoite -> tavoite.get(Kieli.FI))
                .containsExactly("Alku", "Tavoite 2", "Tavoite 1");
        TestTransaction.flagForCommit();
        TestTransaction.end();
    }

    @Test
    public void testSamaTekstikappaleUseammassaPerusteessaKopiointiTallennettaessa() {
        BiFunction<Long, Long, Boolean> idsEquals = Long::equals;
        testKopiointi(KoulutusTyyppi.VARHAISKASVATUS, idsEquals);
    }

    @Test
    public void testSamaTekstikappaleUseammassaPerusteessaKopiointiTallennettaessa_ammatillinen() {
        BiFunction<Long, Long, Boolean> idsNotEquals = (id1, id2) -> !id1.equals(id2);
        testKopiointi(KoulutusTyyppi.PERUSTUTKINTO, idsNotEquals);
    }

    private void testKopiointi(KoulutusTyyppi koulutusTyyppi, BiFunction<Long, Long, Boolean> testFunction) {
        startNewTransaction();

        PerusteprojektiDto projekti1 = ppTestUtils.createPerusteprojekti(ppl -> {
            ppl.setKoulutustyyppi(koulutusTyyppi.toString());
            ppl.setTyyppi(PerusteTyyppi.NORMAALI);
        });

        PerusteenOsaViiteDto.Matala perusteenOsaViiteDto1 = perusteService.addSisaltoUUSI(
                projekti1.getPeruste().getIdLong(),
                null,
                new PerusteenOsaViiteDto.Matala(new TekstiKappaleDto()));
        PerusteenOsaViite viite1 = perusteenOsaViiteRepository.findOne(perusteenOsaViiteDto1.getId());

        PerusteprojektiDto projekti2 = ppTestUtils.createPerusteprojekti(ppl -> {
            ppl.setKoulutustyyppi(koulutusTyyppi.toString());
            ppl.setTyyppi(PerusteTyyppi.NORMAALI);
        });

        PerusteenOsaViiteDto.Matala perusteenOsaViiteDto2 = perusteService.addSisaltoUUSI(
                projekti2.getPeruste().getIdLong(),
                null,
                new PerusteenOsaViiteDto.Matala(new TekstiKappaleDto()));

        PerusteenOsaViite viite2 = perusteenOsaViiteRepository.findOne(perusteenOsaViiteDto2.getId());
        viite2.setPerusteenOsa(viite1.getPerusteenOsa());
        perusteenOsaViiteRepository.save(viite2);

        perusteenOsaViiteDto2 =  perusteenOsaViiteService.getSisalto(projekti2.getPeruste().getIdLong(), viite2.getId(), PerusteenOsaViiteDto.Matala.class);
        assertThat(perusteenOsaViiteDto1.getPerusteenOsa().getId()).isEqualTo(perusteenOsaViiteDto2.getPerusteenOsa().getId());

        Perusteprojekti perusteProjekti1 = perusteprojektiRepository.findById(projekti1.getId()).get();
        perusteProjekti1.setTila(ProjektiTila.POISTETTU);
        perusteprojektiRepository.saveAndFlush(perusteProjekti1);

        perusteenOsaService.lock(perusteenOsaViiteDto2.getPerusteenOsa().getId());
        perusteenOsaService.update(projekti2.getPeruste().getIdLong(), perusteenOsaViiteDto2.getId(), new UpdateDto<>(perusteenOsaViiteDto2.getPerusteenOsa()));

        perusteenOsaViiteDto2 =  perusteenOsaViiteService.getSisalto(projekti2.getPeruste().getIdLong(), viite2.getId(), PerusteenOsaViiteDto.Matala.class);
        assertThat(perusteenOsaViiteDto1.getPerusteenOsa().getId()).isEqualTo(perusteenOsaViiteDto2.getPerusteenOsa().getId());

        perusteProjekti1.setTila(ProjektiTila.LAADINTA);
        perusteprojektiRepository.saveAndFlush(perusteProjekti1);

        startNewTransaction();

        perusteenOsaService.update(projekti2.getPeruste().getIdLong(), perusteenOsaViiteDto2.getId(), new UpdateDto<>(perusteenOsaViiteDto2.getPerusteenOsa()));

        perusteenOsaViiteDto2 =  perusteenOsaViiteService.getSisalto(projekti2.getPeruste().getIdLong(), viite2.getId(), PerusteenOsaViiteDto.Matala.class);
        assertThat(testFunction.apply(perusteenOsaViiteDto1.getPerusteenOsa().getId(), perusteenOsaViiteDto2.getPerusteenOsa().getId())).isTrue();
    }
}
