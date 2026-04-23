package com.objectspace.springHibernate;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RestrictedPartyDao extends JpaRepository<RestrictedParty, Integer>
{
  Optional<RestrictedParty> findByName(String name);
}
