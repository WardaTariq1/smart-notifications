package com.portfolio.focusstream
import org.junit.Test
import org.junit.Assert.assertEquals
class ClassifierTest { @Test fun classification(){assertEquals("Priority",Classifier.category("Security alert",""));assertEquals("Planning",Classifier.category("Meeting", "Tomorrow"));assertEquals("Promotions",Classifier.category("Discount","Offer"))} }
