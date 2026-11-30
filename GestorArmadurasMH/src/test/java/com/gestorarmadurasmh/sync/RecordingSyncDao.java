package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.domain.enums.Language;
import com.gestorarmadurasmh.sync.model.ArmorPieceWrite;
import com.gestorarmadurasmh.sync.model.ArmorSetWrite;
import com.gestorarmadurasmh.sync.model.BonusWrite;
import com.gestorarmadurasmh.sync.model.CharmWrite;
import com.gestorarmadurasmh.sync.model.ItemWrite;
import com.gestorarmadurasmh.sync.model.SkillWrite;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class RecordingSyncDao implements SyncDao {

    private final Map<Endpoint, Map<Language, SyncState>> states = new EnumMap<>(Endpoint.class);
    private final List<SkillWrite> skills = new ArrayList<>();
    private final List<ItemWrite> items = new ArrayList<>();
    private final List<ArmorSetWrite> armorSets = new ArrayList<>();
    private final List<ArmorPieceWrite> armorPieces = new ArrayList<>();
    private final List<CharmWrite> charms = new ArrayList<>();
    private final Map<Integer, List<BonusWrite>> bonuses = new HashMap<>();

    @Override
    public Optional<SyncState> findState(Endpoint endpoint, Language language) {
        return Optional.ofNullable(states.getOrDefault(endpoint, Map.of()).get(language));
    }

    @Override
    public void markRunning(Endpoint endpoint, Language language, String sourceVersion) {
        putState(endpoint, language, SyncStatus.RUNNING, sourceVersion, null);
    }

    @Override
    public void markSuccess(Endpoint endpoint, Language language, String sourceVersion, String message) {
        putState(endpoint, language, SyncStatus.SUCCESS, sourceVersion, message);
    }

    @Override
    public void markFailed(Endpoint endpoint, Language language, String sourceVersion, String message) {
        putState(endpoint, language, SyncStatus.FAILED, sourceVersion, message);
    }

    @Override
    public void runInTransaction(Runnable work) {
        work.run();
    }

    @Override
    public void writeSkill(SkillWrite skill) {
        skills.add(skill);
    }

    @Override
    public void writeItem(ItemWrite item) {
        items.add(item);
    }

    @Override
    public void writeArmorSet(ArmorSetWrite armorSet) {
        armorSets.add(armorSet);
    }

    @Override
    public void writeArmorPiece(ArmorPieceWrite armorPiece) {
        armorPieces.add(armorPiece);
    }

    @Override
    public void writeCharm(CharmWrite charm) {
        charms.add(charm);
    }

    @Override
    public void replaceBonuses(int armorSetId, List<BonusWrite> bonuses) {
        this.bonuses.put(armorSetId, List.copyOf(bonuses));
    }

    List<SkillWrite> skills() {
        return List.copyOf(skills);
    }

    List<ItemWrite> items() {
        return List.copyOf(items);
    }

    List<ArmorSetWrite> armorSets() {
        return List.copyOf(armorSets);
    }

    List<ArmorPieceWrite> armorPieces() {
        return List.copyOf(armorPieces);
    }

    List<CharmWrite> charms() {
        return List.copyOf(charms);
    }

    Map<Integer, List<BonusWrite>> bonuses() {
        return Map.copyOf(bonuses);
    }

    private void putState(Endpoint endpoint, Language language, SyncStatus status,
                          String sourceVersion, String message) {
        states.computeIfAbsent(endpoint, key -> new EnumMap<>(Language.class))
                .put(language, new SyncState(endpoint, language, status, sourceVersion,
                        Instant.now().toString(), message));
    }
}
