package com.gestorarmadurasmh.service;

import com.gestorarmadurasmh.dao.exception.DaoException;
import com.gestorarmadurasmh.dao.interfaces.SkillDao;
import com.gestorarmadurasmh.dao.projection.NamedOptionProjection;
import com.gestorarmadurasmh.service.dto.NamedOption;
import com.gestorarmadurasmh.service.exception.ServiceException;

import java.util.List;
import java.util.Objects;

public class DefaultReferenceDataService implements ReferenceDataService {

    private final SkillDao skillDao;
    private final LanguageContext languageContext;

    public DefaultReferenceDataService(SkillDao skillDao, LanguageContext languageContext) {
        this.skillDao = Objects.requireNonNull(skillDao, "skillDao");
        this.languageContext = Objects.requireNonNull(languageContext, "languageContext");
    }

    @Override
    public List<NamedOption> listSkills() {
        try {
            return skillDao.findAllOptions(languageContext.getLanguage()).stream()
                    .map(this::toOption)
                    .toList();
        } catch (DaoException e) {
            throw new ServiceException("No se pudieron cargar las habilidades.", e);
        }
    }

    private NamedOption toOption(NamedOptionProjection projection) {
        return new NamedOption(projection.id(), projection.name());
    }
}
