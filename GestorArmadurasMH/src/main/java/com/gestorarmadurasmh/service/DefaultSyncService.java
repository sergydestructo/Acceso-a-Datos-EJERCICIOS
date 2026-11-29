package com.gestorarmadurasmh.service;

import com.gestorarmadurasmh.dao.exception.DaoException;
import com.gestorarmadurasmh.service.dto.SyncResult;
import com.gestorarmadurasmh.service.exception.ServiceException;
import com.gestorarmadurasmh.sync.SyncCoordinator;
import com.gestorarmadurasmh.sync.SyncException;
import com.gestorarmadurasmh.sync.SyncReport;

import java.util.Objects;

public class DefaultSyncService implements SyncService {

    private final SyncCoordinatorFactory coordinatorFactory;

    public DefaultSyncService(SyncCoordinatorFactory coordinatorFactory) {
        this.coordinatorFactory = Objects.requireNonNull(coordinatorFactory, "coordinatorFactory");
    }

    @Override
    public SyncResult synchronize(boolean force) {
        try {
            SyncReport report = coordinatorFactory.create(force).sync();
            return new SyncResult(
                    report.sourceVersion(),
                    report.processed().stream().map(Enum::name).toList(),
                    report.skipped().stream().map(Enum::name).toList(),
                    report.errors().entrySet().stream()
                            .collect(java.util.stream.Collectors.toMap(e -> e.getKey().name(), java.util.Map.Entry::getValue))
            );
        } catch (SyncException | DaoException e) {
            throw new ServiceException("No se pudo completar la sincronización.", e);
        } catch (RuntimeException e) {
            throw new ServiceException("Error inesperado durante la sincronización.", e);
        }
    }

    @FunctionalInterface
    public interface SyncCoordinatorFactory {
        SyncCoordinator create(boolean force);
    }
}
