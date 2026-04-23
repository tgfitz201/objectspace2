select key, oid, last_Mod, name, address1, country 
	from RestrictedParty 
	where oid < ?
