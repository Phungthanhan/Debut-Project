package org.example.goalinproject.class_service_management;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
        WorkshopLifecycleTest.class,
        CoachingEnrollmentTest.class,
        SmartBookingOneToOneTest.class
})
public class MasterServiceManagementSuite {
    // Chỉ cần chạy file này, 60+ Testcases sẽ được thực thi.
}