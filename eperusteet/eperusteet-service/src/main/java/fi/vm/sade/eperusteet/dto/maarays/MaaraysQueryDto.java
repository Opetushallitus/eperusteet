package fi.vm.sade.eperusteet.dto.maarays;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fi.vm.sade.eperusteet.domain.Kieli;
import fi.vm.sade.eperusteet.domain.maarays.MaaraysTila;
import fi.vm.sade.eperusteet.domain.maarays.MaaraysTyyppi;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MaaraysQueryDto {
    private String nimi = "";
    private Kieli kieli = Kieli.FI;
    private MaaraysTyyppi tyyppi;
    private List<String> koulutustyypit;
    private Long maaraysId;
    private boolean tuleva;
    private boolean voimassa;
    private boolean paattynyt;
    private boolean luonnos;
    private boolean julkaistu;
    private boolean poistettu;
    private Integer sivu = 0;
    private Integer sivukoko = 10;
    private String jarjestysTapa = "nimi";
    private Sort.Direction jarjestys = Sort.Direction.ASC;

    @JsonIgnore
    public List<MaaraysTila> getTilat() {
        boolean eiTilarajausta = !luonnos && !julkaistu && !poistettu;
        List<MaaraysTila> tilat = new ArrayList<>();
        if (luonnos || eiTilarajausta) {
            tilat.add(MaaraysTila.LUONNOS);
        }
        if (julkaistu || eiTilarajausta) {
            tilat.add(MaaraysTila.JULKAISTU);
        }
        if (poistettu) {
            tilat.add(MaaraysTila.POISTETTU);
        }
        return tilat;
    }
}
