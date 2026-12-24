package com.ck8.sepulchremaster.compliance;

import lombok.Value;

@Value
public class ComplianceAuditEntry
{
	String featureName;
	ComplianceStatus status;
	boolean implemented;
	String rationale;
	String reference;
}
