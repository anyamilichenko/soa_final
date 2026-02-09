package ru.itmo.api;

import jakarta.ejb.Remote;

@Remote
public interface DirectoryServiceRemote {
    String findDragonByCaveDepth(boolean max, int page, int size);

    String moveTeamToCave(String teamId, double caveId, int page, int size);
}
