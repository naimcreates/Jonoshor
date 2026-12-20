package com.example.Jonossor.factory;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.Jonossor.dto.IssueRequest;
import com.example.Jonossor.exception.InvalidOperationException;
import com.example.Jonossor.model.CorruptionIssue;
import com.example.Jonossor.model.CrimeIssue;
import com.example.Jonossor.model.FakeNewsIssue;
import com.example.Jonossor.model.Issue;
import com.example.Jonossor.model.PublicServiceIssue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IssueFactoryTest {
    private IssueFactory issueFactory;

    @BeforeEach
    void setUp() { issueFactory = new IssueFactory(); }

    @Test
    void createsCorruptionIssue() { assertInstanceOf(CorruptionIssue.class, issueFactory.create(request("CORRUPTION"))); }

    @Test
    void createsCrimeIssue() { assertInstanceOf(CrimeIssue.class, issueFactory.create(request("CRIME"))); }

    @Test
    void createsFakeNewsIssue() { assertInstanceOf(FakeNewsIssue.class, issueFactory.create(request("FAKE_NEWS"))); }

    @Test
    void createsPublicServiceIssue() { assertInstanceOf(PublicServiceIssue.class, issueFactory.create(request("PUBLIC_SERVICE"))); }

    @Test
    void unknownTypeThrowsInvalidOperation() {
        assertThrows(InvalidOperationException.class, () -> issueFactory.create(request("NOT_A_TYPE")));
    }

    private IssueRequest request(String type) {
        IssueRequest request = new IssueRequest();
        request.setType(type);
        request.setTitle("কাল্পনিক ইস্যুর শিরোনাম");
        request.setDescription("এটি একটি কাল্পনিক বিবরণ, যা পরীক্ষার জন্য যথেষ্ট দীর্ঘ এবং বাস্তব কোনো ঘটনা নয়।");
        request.setDistrict("ঢাকা");
        return request;
    }
}
