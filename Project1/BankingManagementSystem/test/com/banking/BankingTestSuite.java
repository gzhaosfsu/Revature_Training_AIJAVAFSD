package com.banking;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

/** Runs every test in the project: right-click > Run As > JUnit Test. */
@Suite
@SuiteDisplayName("Banking Management System - all tests")
@IncludeEngines("junit-jupiter")
@SelectPackages("com.banking")
class BankingTestSuite {
}