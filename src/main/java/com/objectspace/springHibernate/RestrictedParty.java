package com.objectspace.springHibernate;

import com.objectspace.beans.SerializableBean;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "RESTRICTED_PARTY_JPA")
public class RestrictedParty extends SerializableBean
{
  /**
   * Main RPS Required Fields *
   */
  @Column(name = "name")
  protected String name;

  @Column(name = "contact_name")
  protected String contactName;

  protected String address1;
  protected String address2;
  protected String address3;
  protected String stateOrProvince;
  protected String country;
  protected String effectiveDate;
  protected String expirationDate;
  protected String type;
  protected String federalAddress;
  protected String sourceUrl;
  protected String description;
  protected String source;
  protected String updateBy;
  protected String akaName;
  protected String externalReferenceId;


  /**
   * Parsed Fields
   */
  protected String nameAndAddress;
  protected String uidText;
  protected String lastName;
  protected String sdnType;
  protected String programList;
  protected String city;
  protected String addressUdi1;
  protected String akaLastname;
  protected String akauid;
  protected String akaType;
  protected String category;
  protected String dateofbirthUID;
  protected String dateOfBirth;
  protected String mainEntry;
  protected String nationalityUID;
  protected String nationalityCountry;
  protected String nationalitymainEntry;
  protected String idUID;
  protected String idType;
  protected String idNumber;
  protected String idCountry;
  protected String issueDate;
  protected String idExpirationDate;
  protected String placefbirthUID;
  protected String placeOfBirth;
  protected String placeofbirthmainEntry;
  protected String citizenUID;
  protected String citizenCountry;
  protected String citizenmainEntry;
  protected String legalbasis;
  protected String regdate;
  protected String nameuid;
  protected String dateofbirthcountry;
  protected String dateofbirthplace;

  public RestrictedParty()
  {
  }

  public String getName()
  {
    return name;
  }

  public void setName(String name)
  {
    this.name = name;
  }

  public String getAddress1()
  {
    return address1;
  }

  public void setAddress1(String address)
  {
    this.address1 = address;
  }

  public String getAddress2()
  {
    return address2;
  }

  public void setAddress2(String address2)
  {
    this.address2 = address2;
  }

  public String getAddress3()
  {
    return address3;
  }

  public void setAddress3(String address3)
  {
    this.address3 = address3;
  }

  public String getContactName()
  {
    return contactName;
  }

  public void setContactName(String contactName)
  {
    this.contactName = contactName;
  }


  public String getEffectiveDate()
  {
    return effectiveDate;
  }

  public void setEffectiveDate(String effectiveDate)
  {
    this.effectiveDate = effectiveDate;
  }

  public String getExpirationDate()
  {
    return expirationDate;
  }

  public void setExpirationDate(String expirationDate)
  {
    this.expirationDate = expirationDate;
  }

  public String getType()
  {
    return type;
  }

  public void setType(String type)
  {
    this.type = type;
  }

  public String getFederalAddress()
  {
    return federalAddress;
  }

  public void setFederalAddress(String federal)
  {
    this.federalAddress = federal;
  }

  public String getSourceUrl()
  {
    return sourceUrl;
  }

  public void setSourceUrl(String sourceUrl)
  {
    this.sourceUrl = sourceUrl;
  }

  public String getNameAndAddress()
  {
    return nameAndAddress;
  }

  public void setNameAndAddress(String nameAndAddress)
  {
    this.nameAndAddress = nameAndAddress;
  }

  public String getCitizenUID()
  {
    return citizenUID;
  }

  public void setCitizenUID(String citizenUID)
  {
    this.citizenUID = citizenUID;
  }

  public String getCitizenCountry()
  {
    return citizenCountry;
  }

  public void setCitizenCountry(String citizenCountry)
  {
    this.citizenCountry = citizenCountry;
  }

  public String getCitizenmainEntry()
  {
    return citizenmainEntry;
  }

  public void setCitizenmainEntry(String citizenmainEntry)
  {
    this.citizenmainEntry = citizenmainEntry;
  }

  public String getPlacefbirthUID()
  {
    return placefbirthUID;
  }

  public void setPlacefbirthUID(String placefbirthUID)
  {
    this.placefbirthUID = placefbirthUID;
  }

  public String getPlaceOfBirth()
  {
    return placeOfBirth;
  }

  public void setPlaceOfBirth(String placeOfBirth)
  {
    this.placeOfBirth = placeOfBirth;
  }

  public String getPlaceofbirthmainEntry()
  {
    return placeofbirthmainEntry;
  }

  public void setPlaceofbirthmainEntry(String placeofbirthmainEntry)
  {
    this.placeofbirthmainEntry = placeofbirthmainEntry;
  }

  public String getIssueDate()
  {
    return issueDate;
  }

  public void setIssueDate(String issueDate)
  {
    this.issueDate = issueDate;
  }

  public String getIDExpirationDate()
  {
    return idExpirationDate;
  }

  public void setIDExpirationDate(String idExpirationDate)
  {
    this.idExpirationDate = idExpirationDate;
  }

  public String getIdUID()
  {
    return idUID;
  }

  public void setIdUID(String idUID)
  {
    this.idUID = idUID;
  }

  public String getIdType()
  {
    return idType;
  }

  public void setIdType(String idType)
  {
    this.idType = idType;
  }

  public String getIdNumber()
  {
    return idNumber;
  }

  public void setIdNumber(String idNumber)
  {
    this.idNumber = idNumber;
  }

  public String getIdCountry()
  {
    return idCountry;
  }

  public void setIdCountry(String idCountry)
  {
    this.idCountry = idCountry;
  }

  public String getNationalityUID()
  {
    return nationalityUID;
  }

  public void setNationalityUID(String nationalityUID)
  {
    this.nationalityUID = nationalityUID;
  }

  public String getNationalityCountry()
  {
    return nationalityCountry;
  }

  public void setNationalityCountry(String nationalityCountry)
  {
    this.nationalityCountry = nationalityCountry;
  }

  public String getNationalitymainEntry()
  {
    return nationalitymainEntry;
  }

  public void setNationalitymainEntry(String nationalitymainEntry)
  {
    this.nationalitymainEntry = nationalitymainEntry;
  }

  public String getDateofbirthUID()
  {
    return dateofbirthUID;
  }

  public void setDateofbirthUID(String dateofbirthUID)
  {
    this.dateofbirthUID = dateofbirthUID;
  }

  public String getDateOfBirth()
  {
    return dateOfBirth;
  }

  public void setDateOfBirth(String dateOfBirth)
  {
    this.dateOfBirth = dateOfBirth;
  }

  public String getMainEntry()
  {
    return mainEntry;
  }

  public void setMainEntry(String mainEntry)
  {
    this.mainEntry = mainEntry;
  }

  public String getCategory()
  {
    return category;
  }

  public void setCategory(String category)
  {
    this.category = category;
  }

  public String getAkaType()
  {
    return akaType;
  }

  public void setAkaType(String akaType)
  {
    this.akaType = akaType;
  }

  public String getAkaUid()
  {
    return akauid;
  }

  public void setAkaUid(String akauid)
  {
    this.akauid = akauid;
  }

  public String getAkaLastName()
  {
    return akaLastname;
  }

  public void setAkaLastName(String akaLastname)
  {
    this.akaLastname = akaLastname;
  }

  public String getCountry()
  {
    return country;
  }

  public void setCountry(String country)
  {
    this.country = country;
  }


  public String getCity()
  {
    return city;
  }

  public void setCity(String city)
  {
    this.city = city;
  }

  public String getAddressUid1()
  {
    return addressUdi1;
  }

  public void setAddressUid1(String addressUdi1)
  {
    this.addressUdi1 = addressUdi1;
  }

  public String getUidText()
  {
    return uidText;
  }

  public void setUidText(String uid)
  {
    this.uidText = uid;
  }

  public String getLastName()
  {
    return lastName;
  }

  public void setLastName(String lastName)
  {
    this.lastName = lastName;
  }

  public String getSdnType()
  {
    return sdnType;
  }

  public void setSdnType(String sdnType)
  {
    this.sdnType = sdnType;
  }

  public String getProgramList()
  {
    return programList;
  }

  public void setProgramList(String programList)
  {
    this.programList = programList;
  }

  public String getURL()
  {
    return sourceUrl;
  }

  public void setURL(String url)
  {
    this.sourceUrl = url;
  }

  public String getDescription()
  {
    return description;
  }

  public void setDescription(String description)
  {
    this.description = description;
  }

  public String getSource()
  {
    return source;
  }

  public void setSource(String source)
  {
    this.source = source;
  }

  public String getUpdateBy()
  {
    return updateBy;
  }

  public void setUpdateBy(String updateBy)
  {
    this.updateBy = updateBy;
  }

  public String getStateOrProvince()
  {
    return stateOrProvince;
  }

  public void setStateOrProvince(String state)
  {
    this.stateOrProvince = state;
  }


  public String getRegdate()
  {
    return regdate;
  }

  public void setRegdate(String regdate)
  {
    this.regdate = regdate;
  }

  public String getLegalbasis()
  {
    return legalbasis;
  }

  public void setLegalbasis(String legalbasis)
  {
    this.legalbasis = legalbasis;
  }


  public String getNameuid()
  {
    return nameuid;
  }

  public void setNameuid(String nameuid)
  {
    this.nameuid = nameuid;
  }


  public String getDateofbirthcountry()
  {
    return dateofbirthcountry;
  }

  public void setDateofbirthcountry(String dateofbirthcountry)
  {
    this.dateofbirthcountry = dateofbirthcountry;
  }


  public String getDateofbirthplace()
  {
    return dateofbirthplace;
  }

  public void setDateofbirthplace(String dateofbirthplace)
  {
    this.dateofbirthplace = dateofbirthplace;
  }


  public String getExternalReferenceId()
  {
    return externalReferenceId;
  }

  public void setExternalReferenceId(String externalreferenceid)
  {
    this.externalReferenceId = externalreferenceid;
  }


}
