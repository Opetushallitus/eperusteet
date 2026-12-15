package fi.vm.sade.eperusteet.dto.tuva;

import java.util.ArrayList;
import java.util.List;
import fi.vm.sade.eperusteet.dto.util.LokalisoituTekstiDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KoulutuksenOsaTavoiteRyhmaDto {
    private Long id;
    private LokalisoituTekstiDto otsikko;
    private List<LokalisoituTekstiDto> tavoitteet = new ArrayList<>();
}
