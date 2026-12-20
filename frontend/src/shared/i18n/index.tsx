import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import type { ReactNode } from 'react';
import { fmtDate, fmtNumber } from '../utils/format';
import type { Lang } from '../utils/format';

/**
 * i18n: Bangla (default) / English, persisted in localStorage.
 * Keys are namespaced per feature (issues.*, claims.*, admin.* ...) so
 * teammates can add their feature's strings without merge conflicts.
 * User-submitted content is never translated — it stays in its own language.
 */

type Dict = Record<string, string>;

const bn: Dict = {
  'nav.brand': 'জনস্বর', 'nav.home': 'ইস্যু দেখুন', 'nav.claims': 'দাবি যাচাই', 'nav.sources': 'উৎস',
  'nav.myIssues': 'আমার ইস্যু', 'nav.myClaims': 'আমার দাবি', 'nav.submit': 'ইস্যু জমা দিন',
  'nav.submitClaim': 'দাবি জমা দিন', 'nav.verifier': 'যাচাই প্যানেল', 'nav.admin': 'প্রশাসন',
  'nav.login': 'লগইন', 'nav.register': 'নিবন্ধন', 'nav.logout': 'লগআউট',
  'nav.languageButton': 'English', 'nav.menu': 'মেনু',
  'home.eyebrow': 'জনস্বার্থে তথ্য, সময়রেখায়', 'home.title': 'গুরুত্বপূর্ণ বিষয়গুলো মনে রাখুন',
  'home.intro': 'জনজীবনের বিষয় জমা দিন, অগ্রগতি অনুসরণ করুন এবং সময়ের সঙ্গে কী ঘটেছে তা দেখুন। ছড়িয়ে পড়া দাবি যাচাই করুন প্রমাণসহ।',
  'home.submit': 'একটি ইস্যু জমা দিন', 'home.searchTitle': 'ইস্যু খুঁজুন',
  'home.keyword': 'শব্দ দিয়ে খুঁজুন', 'home.keywordPlaceholder': 'শিরোনাম বা বিবরণ',
  'home.district': 'জেলা', 'home.allDistricts': 'সব জেলা',
  'home.resultsTitle': 'চলমান জনস্বার্থের ইস্যু', 'home.resultCount': '{n}টি ইস্যু',
  'home.empty': 'এই অনুসন্ধানে কোনো প্রকাশিত ইস্যু পাওয়া যায়নি।',
  'home.footer': 'জনস্বর — জনস্বার্থের বিষয়গুলোর দীর্ঘমেয়াদি নথি',
  'filter.status': 'অবস্থা', 'filter.allStatuses': 'সব অবস্থা', 'filter.type': 'ধরন',
  'filter.allTypes': 'সব ধরন', 'filter.sort': 'সাজান', 'filter.newest': 'নতুন আগে',
  'filter.oldest': 'পুরোনো আগে', 'filter.longestUnresolved': 'দীর্ঘদিন অমীমাংসিত',
  'btn.search': 'খুঁজুন', 'btn.clear': 'পরিষ্কার', 'btn.details': 'বিস্তারিত',
  'btn.previous': 'আগের পৃষ্ঠা', 'btn.next': 'পরের পৃষ্ঠা', 'btn.refresh': 'রিফ্রেশ',
  'btn.cancel': 'বাতিল', 'btn.close': 'বন্ধ করুন', 'btn.submit': 'জমা দিন', 'btn.delete': 'মুছুন',
  'btn.back': '← ফিরে যান', 'btn.loading': 'অপেক্ষা করুন…',
  'common.loading': 'লোড হচ্ছে…', 'common.error': 'কিছু একটা সমস্যা হয়েছে।',
  'common.networkError': 'সার্ভারের সঙ্গে সংযোগ করা যায়নি। অ্যাপ চালু আছে কি না দেখুন।',
  'common.pageOf': 'পৃষ্ঠা {page} / {total}', 'common.submittedBy': 'জমা দিয়েছেন: {name}',
  'common.district': 'জেলা: {district}', 'common.created': 'জমা: {date}',
  'common.source': 'তথ্যসূত্র দেখুন', 'common.system': 'সিস্টেম',
  'common.loginRequired': 'এই কাজের জন্য লগইন করুন।',
  'auth.account': 'আপনার অ্যাকাউন্ট', 'auth.loginTitle': 'লগইন', 'auth.loginIntro': 'আপনার ইস্যু ও সময়রেখা দেখতে প্রবেশ করুন।',
  'auth.email': 'ইমেইল', 'auth.password': 'পাসওয়ার্ড', 'auth.login': 'লগইন করুন',
  'auth.newHere': 'নতুন এখানে?', 'auth.createAccount': 'অ্যাকাউন্ট তৈরি করুন',
  'auth.registerTitle': 'নাগরিক অ্যাকাউন্ট তৈরি', 'auth.registerIntro': 'নিবন্ধনের পর আপনার ভূমিকা হবে নাগরিক।',
  'auth.name': 'নাম', 'auth.passwordHint': 'কমপক্ষে ৮টি অক্ষর ব্যবহার করুন।',
  'auth.register': 'নিবন্ধন করুন', 'auth.alreadyRegistered': 'আগে থেকেই অ্যাকাউন্ট আছে?',
  'auth.loginLink': 'লগইন করুন',
  'status.PENDING_APPROVAL': 'অনুমোদনের অপেক্ষায়', 'status.REJECTED': 'প্রত্যাখ্যাত',
  'status.REPORTED': 'প্রকাশিত', 'status.UNDER_INVESTIGATION': 'তদন্ত চলছে',
  'status.IN_COURT': 'আদালতে', 'status.RESOLVED': 'সমাধান হয়েছে', 'status.STALLED': 'স্থগিত',
  'type.CORRUPTION': 'দুর্নীতি', 'type.CRIME': 'অপরাধ', 'type.FAKE_NEWS': 'ভুয়া খবর',
  'type.PUBLIC_SERVICE': 'জনসেবা',
  'details.back': '← সব ইস্যু', 'details.timelineTitle': 'ইস্যুর সময়রেখা',
  'details.timelineFormTitle': 'সময়রেখায় অগ্রগতি যোগ করুন', 'details.title': 'শিরোনাম',
  'details.details': 'বিবরণ', 'details.sourceOptional': 'উৎস লিংক (ঐচ্ছিক)',
  'details.addTimeline': 'সময়রেখায় যোগ করুন', 'details.statusTitle': 'ইস্যুর অবস্থা পরিবর্তন',
  'details.nextStatus': 'পরবর্তী অবস্থা', 'details.noteOptional': 'নোট (ঐচ্ছিক)',
  'details.update': 'আপডেট', 'details.estimatedAmount': 'আনুমানিক অর্থ',
  'details.organization': 'সংশ্লিষ্ট প্রতিষ্ঠান', 'details.crimeType': 'ঘটনার ধরন',
  'details.policeCaseNumber': 'মামলা নম্বর', 'details.claimText': 'দাবির বিবরণ',
  'details.spreadPlatform': 'ছড়ানোর মাধ্যম', 'details.authority': 'সংশ্লিষ্ট কর্তৃপক্ষ',
  'details.affectedPeople': 'প্রভাবিত মানুষ',
  'details.unresolvedDays': '{n} দিন ধরে অমীমাংসিত', 'details.severity': 'তীব্রতার মান: {n}/১০',
  'details.rejectionReason': 'প্রত্যাখ্যানের কারণ: {reason}',
  'details.timelineCount': '{n}টি আপডেট', 'details.emptyTimeline': 'এখনও কোনো সময়রেখা আপডেট নেই।',
  'details.addedBy': 'যোগ করেছেন: {name}', 'details.timelineAdded': 'সময়রেখায় আপডেট যোগ হয়েছে।',
  'details.statusUpdated': 'ইস্যুর অবস্থা আপডেট হয়েছে।', 'currency.bdt': 'টাকা',
  'details.linkedClaims': 'সংযুক্ত দাবি', 'details.noLinkedClaims': 'এই ইস্যুর সঙ্গে কোনো দাবি সংযুক্ত নেই।',
  'submit.eyebrow': 'আপনার প্রতিবেদন', 'submit.title': 'নতুন ইস্যু জমা দিন',
  'submit.intro': 'জমা দেওয়ার পর প্রশাসকের অনুমোদন না হওয়া পর্যন্ত ইস্যুটি প্রকাশ্যে দেখা যাবে না।',
  'submit.type': 'ইস্যুর ধরন', 'submit.typePlaceholder': 'ধরন নির্বাচন করুন',
  'submit.titleLabel': 'শিরোনাম', 'submit.titleHelp': '১০ থেকে ২০০ অক্ষরের মধ্যে।',
  'submit.description': 'বিবরণ', 'submit.descriptionHelp': 'কমপক্ষে ৫০ অক্ষরে বিষয়টি ব্যাখ্যা করুন।',
  'submit.district': 'জেলা', 'submit.districtPlaceholder': 'জেলা নির্বাচন করুন',
  'submit.source': 'তথ্যসূত্রের লিংক (ঐচ্ছিক)', 'submit.submit': 'অনুমোদনের জন্য জমা দিন',
  'submit.amount': 'আনুমানিক অর্থের পরিমাণ (টাকা)', 'submit.organization': 'সংশ্লিষ্ট প্রতিষ্ঠানের নাম',
  'submit.crimeType': 'ঘটনার ধরন', 'submit.policeCaseNumber': 'মামলা নম্বর (ঐচ্ছিক)',
  'submit.claimText': 'যে দাবিটি ছড়িয়েছে', 'submit.spreadPlatform': 'যেখানে ছড়িয়েছে',
  'submit.authority': 'সংশ্লিষ্ট কর্তৃপক্ষ', 'submit.affectedPeople': 'প্রভাবিত মানুষের আনুমানিক সংখ্যা',
  'submit.success': 'ইস্যু জমা হয়েছে। অনুমোদনের পর প্রকাশিত হবে।',
  'my.eyebrow': 'আপনার অবদান', 'my.title': 'আমার জমা দেওয়া ইস্যু', 'my.newIssue': 'নতুন ইস্যু',
  'my.empty': 'আপনি এখনও কোনো ইস্যু জমা দেননি।',
  'my.claimsTitle': 'আমার জমা দেওয়া দাবি', 'my.claimsEmpty': 'আপনি এখনও কোনো দাবি জমা দেননি।',
  'my.newClaim': 'নতুন দাবি',
  'admin.eyebrow': 'পর্যালোচনা ও পরিসংখ্যান', 'admin.title': 'প্রশাসন প্যানেল',
  'admin.statusStats': 'অবস্থা অনুযায়ী মোট', 'admin.typeStats': 'ধরন অনুযায়ী মোট',
  'admin.pending': 'অনুমোদনের অপেক্ষায়', 'admin.rejectTitle': 'ইস্যু প্রত্যাখ্যান',
  'admin.rejectHelp': 'প্রত্যাখ্যানের কারণ কমপক্ষে ১০ অক্ষরে লিখুন।', 'admin.reason': 'কারণ',
  'admin.confirmReject': 'প্রত্যাখ্যান নিশ্চিত করুন', 'admin.approve': 'অনুমোদন',
  'admin.reject': 'প্রত্যাখ্যান', 'admin.emptyPending': 'অনুমোদনের অপেক্ষায় কোনো ইস্যু নেই।',
  'admin.districtSubmitter': 'জেলা: {district} · জমাদানকারী: {name}',
  'admin.reports': 'রিপোর্ট পর্যালোচনা', 'admin.reportsEmpty': 'কোনো রিপোর্ট নেই।',
  'admin.reportTarget': '{type} #{id}', 'admin.reportReason': 'কারণ: {reason}',
  'admin.reportedBy': 'রিপোর্ট করেছেন: {name}',
  'admin.actionDismiss': 'খারিজ করুন', 'admin.actionHide': 'কনটেন্ট লুকান',
  'admin.actionRestore': 'কনটেন্ট ফিরিয়ে আনুন', 'admin.resolutionNote': 'নোট (ঐচ্ছিক)',
  'admin.resolve': 'সমাধান করুন', 'admin.allReports': 'সব রিপোর্ট',
  'reportStatus.OPEN': 'খোলা', 'reportStatus.RESOLVED': 'সমাধান হয়েছে', 'reportStatus.DISMISSED': 'খারিজ',
  'reportTarget.ISSUE': 'ইস্যু', 'reportTarget.CLAIM': 'দাবি',
  'claims.eyebrow': 'সত্য যাচাই', 'claims.title': 'দাবি যাচাই',
  'claims.intro': 'ছড়িয়ে পড়া দাবি জমা দিন; যাচাইকারীরা প্রমাণ ও উৎসসহ রায় দেন।',
  'claims.search': 'শব্দ দিয়ে খুঁজুন', 'claims.searchPlaceholder': 'শিরোনাম বা দাবির বিবরণ',
  'claims.allStatuses': 'সব অবস্থা', 'claims.resultCount': '{n}টি দাবি',
  'claims.empty': 'এই অনুসন্ধানে কোনো দাবি পাওয়া যায়নি।', 'claims.submit': 'একটি দাবি জমা দিন',
  'claims.back': '← সব দাবি', 'claims.statement': 'দাবির বিবরণ',
  'claims.linkedIssue': 'সংযুক্ত ইস্যু', 'claims.viewIssue': 'ইস্যুটি দেখুন',
  'claims.verifications': 'যাচাইয়ের ইতিহাস', 'claims.noVerifications': 'এখনও কোনো যাচাই হয়নি।',
  'claims.corrections': 'সংশোধনীর ইতিহাস', 'claims.noCorrections': 'কোনো সংশোধনী নেই।',
  'claims.verifiedBy': 'যাচাই করেছেন: {name}', 'claims.rationale': 'যুক্তি',
  'claims.sources': 'উৎস', 'claims.level': 'যাচাইয়ের স্তর',
  'claimStatus.UNVERIFIED': 'যাচাই হয়নি', 'claimStatus.UNDER_REVIEW': 'যাচাই চলছে',
  'claimStatus.VERIFIED': 'সত্য', 'claimStatus.FALSE': 'মিথ্যা', 'claimStatus.MISLEADING': 'বিভ্রান্তিকর',
  'verdict.VERIFIED': 'সত্য', 'verdict.FALSE': 'মিথ্যা', 'verdict.MISLEADING': 'বিভ্রান্তিকর',
  'level.COMMUNITY': 'কমিউনিটি', 'level.EXPERT': 'বিশেষজ্ঞ', 'level.OFFICIAL': 'দাপ্তরিক',
  'submitClaim.eyebrow': 'যাচাইয়ের জন্য', 'submitClaim.title': 'নতুন দাবি জমা দিন',
  'submitClaim.intro': 'যে দাবিটি যাচাই করা দরকার তা লিখুন। যাচাইকারীরা প্রমাণ দেখে রায় দেবেন।',
  'submitClaim.titleLabel': 'শিরোনাম', 'submitClaim.statement': 'দাবিটি কী?',
  'submitClaim.statementHelp': 'দাবিটি ঠিক যেভাবে ছড়িয়েছে সেভাবে লিখুন, কমপক্ষে ২০ অক্ষরে। শিরোনাম কমপক্ষে ১০ অক্ষর।',
  'submitClaim.source': 'যেখানে দেখেছেন তার লিংক (ঐচ্ছিক)',
  'submitClaim.issueId': 'সংযুক্ত ইস্যুর আইডি (ঐচ্ছিক)',
  'submitClaim.issueIdHelp': 'ইস্যুর পৃষ্ঠার ঠিকানায় থাকা নম্বরটি দিন।',
  'submitClaim.submit': 'যাচাইয়ের জন্য জমা দিন',
  'submitClaim.success': 'দাবি জমা হয়েছে। যাচাইয়ের অপেক্ষায় আছে।',
  'evidence.title': 'প্রমাণ', 'evidence.empty': 'এখনও কোনো প্রমাণ যোগ হয়নি।',
  'evidence.upload': 'প্রমাণ আপলোড করুন', 'evidence.file': 'ফাইল',
  'evidence.fileHelp': 'ছবি, PDF, DOC/DOCX বা TXT — সর্বোচ্চ ১০ MB।',
  'evidence.description': 'বিবরণ (ঐচ্ছিক)', 'evidence.download': 'ডাউনলোড',
  'evidence.uploadedBy': 'আপলোড করেছেন: {name}', 'evidence.uploadSuccess': 'প্রমাণ আপলোড হয়েছে।',
  'evidence.loginToUpload': 'প্রমাণ যোগ করতে লগইন করুন।',
  'sources.eyebrow': 'উৎসের বিশ্বাসযোগ্যতা', 'sources.title': 'তথ্য উৎস',
  'sources.intro': 'যাচাইয়ের রায়ের ভিত্তিতে প্রতিটি উৎসের বিশ্বাসযোগ্যতা স্কোর হালনাগাদ হয়।',
  'sources.name': 'উৎসের নাম', 'sources.url': 'ওয়েব ঠিকানা (URL)', 'sources.type': 'ধরন',
  'sources.score': 'বিশ্বাসযোগ্যতা', 'sources.add': 'উৎস যোগ করুন',
  'sources.empty': 'এখনও কোনো উৎস যোগ হয়নি।', 'sources.addTitle': 'নতুন উৎস যোগ করুন',
  'sources.addSuccess': 'উৎস যোগ হয়েছে।',
  'sourceType.NEWS': 'সংবাদমাধ্যম', 'sourceType.GOVERNMENT': 'সরকারি',
  'sourceType.SOCIAL': 'সামাজিক মাধ্যম', 'sourceType.OTHER': 'অন্যান্য',
  'verifier.eyebrow': 'যাচাইকারীর কাজ', 'verifier.title': 'যাচাই প্যানেল',
  'verifier.intro': 'যাচাইয়ের অপেক্ষায় থাকা দাবিগুলো পুরোনো থেকে নতুন ক্রমে।',
  'verifier.queueEmpty': 'যাচাইয়ের অপেক্ষায় কোনো দাবি নেই।',
  'verifier.startReview': 'যাচাই শুরু করুন', 'verifier.giveVerdict': 'রায় দিন',
  'verifier.verdict': 'রায়', 'verifier.level': 'যাচাইয়ের স্তর',
  'verifier.rationale': 'যুক্তি / ব্যাখ্যা',
  'verifier.rationaleHelp': 'কেন এই রায় — প্রমাণের ভিত্তিতে সংক্ষেপে লিখুন।',
  'verifier.sourceLinks': 'উৎস লিংক (প্রতি লাইনে একটি)',
  'verifier.submitVerdict': 'রায় জমা দিন', 'verifier.verdictSuccess': 'রায় প্রকাশিত হয়েছে।',
  'verifier.viewClaim': 'দাবিটি দেখুন',
  'reports.report': 'রিপোর্ট করুন', 'reports.title': 'এই কনটেন্ট রিপোর্ট করুন',
  'reports.reason': 'কারণ', 'reports.reasonHelp': 'কেন রিপোর্ট করছেন তা লিখুন।',
  'reports.submit': 'রিপোর্ট জমা দিন', 'reports.success': 'রিপোর্ট জমা হয়েছে। ধন্যবাদ।',
  'reports.loginToReport': 'রিপোর্ট করতে লগইন করুন।',
};

const en: Dict = {
  'nav.brand': 'Jonoshor', 'nav.home': 'Browse issues', 'nav.claims': 'Fact check',
  'nav.sources': 'Sources', 'nav.myIssues': 'My issues', 'nav.myClaims': 'My claims',
  'nav.submit': 'Submit an issue', 'nav.submitClaim': 'Submit a claim',
  'nav.verifier': 'Verifier panel', 'nav.admin': 'Admin', 'nav.login': 'Log in',
  'nav.register': 'Register', 'nav.logout': 'Log out', 'nav.languageButton': 'বাংলা',
  'nav.menu': 'Menu',
  'home.eyebrow': 'Public issues, kept on the record', 'home.title': 'Keep important issues in view',
  'home.intro': 'Submit public-interest issues, follow their progress, and see what happens over time. Check circulating claims against evidence.',
  'home.submit': 'Submit an issue', 'home.searchTitle': 'Find issues',
  'home.keyword': 'Search by keyword', 'home.keywordPlaceholder': 'Title or description',
  'home.district': 'District', 'home.allDistricts': 'All districts',
  'home.resultsTitle': 'Public-interest issues', 'home.resultCount': '{n} issues',
  'home.empty': 'No public issues match this search.',
  'home.footer': 'Jonoshor — a long-term record of public-interest issues',
  'filter.status': 'Status', 'filter.allStatuses': 'All statuses', 'filter.type': 'Type',
  'filter.allTypes': 'All types', 'filter.sort': 'Sort by', 'filter.newest': 'Newest first',
  'filter.oldest': 'Oldest first', 'filter.longestUnresolved': 'Longest unresolved',
  'btn.search': 'Search', 'btn.clear': 'Clear', 'btn.details': 'Details',
  'btn.previous': 'Previous page', 'btn.next': 'Next page', 'btn.refresh': 'Refresh',
  'btn.cancel': 'Cancel', 'btn.close': 'Close', 'btn.submit': 'Submit', 'btn.delete': 'Delete',
  'btn.back': '← Back', 'btn.loading': 'Please wait…',
  'common.loading': 'Loading…', 'common.error': 'Something went wrong.',
  'common.networkError': 'Could not connect to the server. Check that the app is running.',
  'common.pageOf': 'Page {page} of {total}', 'common.submittedBy': 'Submitted by: {name}',
  'common.district': 'District: {district}', 'common.created': 'Submitted: {date}',
  'common.source': 'View source', 'common.system': 'System',
  'common.loginRequired': 'Please log in to do this.',
  'auth.account': 'Your account', 'auth.loginTitle': 'Log in', 'auth.loginIntro': 'Sign in to view your issues and timelines.',
  'auth.email': 'Email', 'auth.password': 'Password', 'auth.login': 'Log in',
  'auth.newHere': 'New here?', 'auth.createAccount': 'Create an account',
  'auth.registerTitle': 'Create a citizen account', 'auth.registerIntro': 'New accounts are registered as citizens.',
  'auth.name': 'Name', 'auth.passwordHint': 'Use at least 8 characters.',
  'auth.register': 'Register', 'auth.alreadyRegistered': 'Already have an account?',
  'auth.loginLink': 'Log in',
  'status.PENDING_APPROVAL': 'Awaiting approval', 'status.REJECTED': 'Rejected',
  'status.REPORTED': 'Reported', 'status.UNDER_INVESTIGATION': 'Under investigation',
  'status.IN_COURT': 'In court', 'status.RESOLVED': 'Resolved', 'status.STALLED': 'Stalled',
  'type.CORRUPTION': 'Corruption', 'type.CRIME': 'Crime', 'type.FAKE_NEWS': 'False information',
  'type.PUBLIC_SERVICE': 'Public service',
  'details.back': '← All issues', 'details.timelineTitle': 'Issue timeline',
  'details.timelineFormTitle': 'Add a timeline update', 'details.title': 'Title',
  'details.details': 'Details', 'details.sourceOptional': 'Source link (optional)',
  'details.addTimeline': 'Add to timeline', 'details.statusTitle': 'Change issue status',
  'details.nextStatus': 'Next status', 'details.noteOptional': 'Note (optional)',
  'details.update': 'Update', 'details.estimatedAmount': 'Estimated amount',
  'details.organization': 'Related organization', 'details.crimeType': 'Incident type',
  'details.policeCaseNumber': 'Police case number', 'details.claimText': 'Claim details',
  'details.spreadPlatform': 'Platform where it spread', 'details.authority': 'Related authority',
  'details.affectedPeople': 'People affected',
  'details.unresolvedDays': 'Unresolved for {n} days', 'details.severity': 'Severity: {n}/10',
  'details.rejectionReason': 'Rejection reason: {reason}',
  'details.timelineCount': '{n} updates', 'details.emptyTimeline': 'There are no timeline updates yet.',
  'details.addedBy': 'Added by: {name}', 'details.timelineAdded': 'Timeline update added.',
  'details.statusUpdated': 'Issue status updated.', 'currency.bdt': 'BDT',
  'details.linkedClaims': 'Linked claims', 'details.noLinkedClaims': 'No claims are linked to this issue.',
  'submit.eyebrow': 'Your report', 'submit.title': 'Submit a new issue',
  'submit.intro': 'Your issue will remain private until an administrator approves it.',
  'submit.type': 'Issue type', 'submit.typePlaceholder': 'Choose a type',
  'submit.titleLabel': 'Title', 'submit.titleHelp': 'Use 10 to 200 characters.',
  'submit.description': 'Description', 'submit.descriptionHelp': 'Describe the issue in at least 50 characters.',
  'submit.district': 'District', 'submit.districtPlaceholder': 'Choose a district',
  'submit.source': 'Source link (optional)', 'submit.submit': 'Submit for approval',
  'submit.amount': 'Estimated amount (BDT)', 'submit.organization': 'Related organization or institution',
  'submit.crimeType': 'Incident type', 'submit.policeCaseNumber': 'Police case number (optional)',
  'submit.claimText': 'Claim that was shared', 'submit.spreadPlatform': 'Where it was shared',
  'submit.authority': 'Related authority', 'submit.affectedPeople': 'Estimated number of people affected',
  'submit.success': 'Issue submitted. It will be published after approval.',
  'my.eyebrow': 'Your contributions', 'my.title': 'Issues I submitted', 'my.newIssue': 'New issue',
  'my.empty': 'You have not submitted any issues yet.',
  'my.claimsTitle': 'Claims I submitted', 'my.claimsEmpty': 'You have not submitted any claims yet.',
  'my.newClaim': 'New claim',
  'admin.eyebrow': 'Review and statistics', 'admin.title': 'Admin panel',
  'admin.statusStats': 'Counts by status', 'admin.typeStats': 'Counts by type',
  'admin.pending': 'Awaiting approval', 'admin.rejectTitle': 'Reject issue',
  'admin.rejectHelp': 'Enter a reason with at least 10 characters.', 'admin.reason': 'Reason',
  'admin.confirmReject': 'Confirm rejection', 'admin.approve': 'Approve',
  'admin.reject': 'Reject', 'admin.emptyPending': 'No issues are awaiting approval.',
  'admin.districtSubmitter': 'District: {district} · Submitted by: {name}',
  'admin.reports': 'Report moderation', 'admin.reportsEmpty': 'No reports.',
  'admin.reportTarget': '{type} #{id}', 'admin.reportReason': 'Reason: {reason}',
  'admin.reportedBy': 'Reported by: {name}',
  'admin.actionDismiss': 'Dismiss', 'admin.actionHide': 'Hide content',
  'admin.actionRestore': 'Restore content', 'admin.resolutionNote': 'Note (optional)',
  'admin.resolve': 'Resolve', 'admin.allReports': 'All reports',
  'reportStatus.OPEN': 'Open', 'reportStatus.RESOLVED': 'Resolved', 'reportStatus.DISMISSED': 'Dismissed',
  'reportTarget.ISSUE': 'Issue', 'reportTarget.CLAIM': 'Claim',
  'claims.eyebrow': 'Fact verification', 'claims.title': 'Check a claim',
  'claims.intro': 'Submit a circulating claim; verifiers publish a verdict with evidence and sources.',
  'claims.search': 'Search by keyword', 'claims.searchPlaceholder': 'Title or claim statement',
  'claims.allStatuses': 'All statuses', 'claims.resultCount': '{n} claims',
  'claims.empty': 'No claims match this search.', 'claims.submit': 'Submit a claim',
  'claims.back': '← All claims', 'claims.statement': 'The claim',
  'claims.linkedIssue': 'Linked issue', 'claims.viewIssue': 'View the issue',
  'claims.verifications': 'Verification history', 'claims.noVerifications': 'No verification yet.',
  'claims.corrections': 'Correction log', 'claims.noCorrections': 'No corrections.',
  'claims.verifiedBy': 'Verified by: {name}', 'claims.rationale': 'Rationale',
  'claims.sources': 'Sources', 'claims.level': 'Verification level',
  'claimStatus.UNVERIFIED': 'Unverified', 'claimStatus.UNDER_REVIEW': 'Under review',
  'claimStatus.VERIFIED': 'Verified', 'claimStatus.FALSE': 'False', 'claimStatus.MISLEADING': 'Misleading',
  'verdict.VERIFIED': 'Verified', 'verdict.FALSE': 'False', 'verdict.MISLEADING': 'Misleading',
  'level.COMMUNITY': 'Community', 'level.EXPERT': 'Expert', 'level.OFFICIAL': 'Official',
  'submitClaim.eyebrow': 'For verification', 'submitClaim.title': 'Submit a new claim',
  'submitClaim.intro': 'Write the claim that needs checking. Verifiers will review the evidence and publish a verdict.',
  'submitClaim.titleLabel': 'Title', 'submitClaim.statement': 'What is the claim?',
  'submitClaim.statementHelp': 'Write the claim exactly as it is circulating, at least 20 characters. Title at least 10 characters.',
  'submitClaim.source': 'Link where you saw it (optional)',
  'submitClaim.issueId': 'Linked issue ID (optional)',
  'submitClaim.issueIdHelp': 'The number in the issue page address.',
  'submitClaim.submit': 'Submit for verification',
  'submitClaim.success': 'Claim submitted. It is awaiting verification.',
  'evidence.title': 'Evidence', 'evidence.empty': 'No evidence added yet.',
  'evidence.upload': 'Upload evidence', 'evidence.file': 'File',
  'evidence.fileHelp': 'Image, PDF, DOC/DOCX or TXT — maximum 10 MB.',
  'evidence.description': 'Description (optional)', 'evidence.download': 'Download',
  'evidence.uploadedBy': 'Uploaded by: {name}', 'evidence.uploadSuccess': 'Evidence uploaded.',
  'evidence.loginToUpload': 'Log in to add evidence.',
  'sources.eyebrow': 'Source reliability', 'sources.title': 'Information sources',
  'sources.intro': 'Each source reliability score is updated from verification verdicts.',
  'sources.name': 'Source name', 'sources.url': 'Web address (URL)', 'sources.type': 'Type',
  'sources.score': 'Reliability', 'sources.add': 'Add source',
  'sources.empty': 'No sources added yet.', 'sources.addTitle': 'Add a new source',
  'sources.addSuccess': 'Source added.',
  'sourceType.NEWS': 'News media', 'sourceType.GOVERNMENT': 'Government',
  'sourceType.SOCIAL': 'Social media', 'sourceType.OTHER': 'Other',
  'verifier.eyebrow': 'Verifier workspace', 'verifier.title': 'Verifier panel',
  'verifier.intro': 'Claims awaiting verification, oldest first.',
  'verifier.queueEmpty': 'No claims are awaiting verification.',
  'verifier.startReview': 'Start review', 'verifier.giveVerdict': 'Give verdict',
  'verifier.verdict': 'Verdict', 'verifier.level': 'Verification level',
  'verifier.rationale': 'Rationale',
  'verifier.rationaleHelp': 'Briefly explain the verdict based on the evidence.',
  'verifier.sourceLinks': 'Source links (one per line)',
  'verifier.submitVerdict': 'Publish verdict', 'verifier.verdictSuccess': 'Verdict published.',
  'verifier.viewClaim': 'View claim',
  'reports.report': 'Report', 'reports.title': 'Report this content',
  'reports.reason': 'Reason', 'reports.reasonHelp': 'Explain why you are reporting this.',
  'reports.submit': 'Submit report', 'reports.success': 'Report submitted. Thank you.',
  'reports.loginToReport': 'Log in to report.',
};

const DICTS: Record<Lang, Dict> = { bn, en };

interface I18nContextValue {
  lang: Lang;
  setLang: (lang: Lang) => void;
  toggleLang: () => void;
  t: (key: string, params?: Record<string, string | number>) => string;
  num: (value: number | null | undefined) => string;
  date: (value: string | null | undefined) => string;
}

const I18nContext = createContext<I18nContextValue | null>(null);

function initialLang(): Lang {
  try {
    return localStorage.getItem('lang') === 'en' ? 'en' : 'bn';
  } catch {
    return 'bn';
  }
}

export function I18nProvider({ children }: { children: ReactNode }) {
  const [lang, setLangState] = useState<Lang>(initialLang);

  const setLang = useCallback((next: Lang) => {
    setLangState(next);
    try {
      localStorage.setItem('lang', next);
    } catch {
      /* storage may be disabled */
    }
  }, []);

  useEffect(() => {
    document.documentElement.lang = lang;
  }, [lang]);

  const value = useMemo<I18nContextValue>(() => {
    const t = (key: string, params?: Record<string, string | number>) => {
      const raw = DICTS[lang][key] ?? DICTS.bn[key] ?? key;
      return raw.replace(/\{([^}]+)\}/g, (match, name: string) =>
        params && name in params ? String(params[name]) : match,
      );
    };
    return {
      lang,
      setLang,
      toggleLang: () => setLang(lang === 'bn' ? 'en' : 'bn'),
      t,
      num: (v) => fmtNumber(v, lang),
      date: (v) => fmtDate(v, lang),
    };
  }, [lang, setLang]);

  return <I18nContext.Provider value={value}>{children}</I18nContext.Provider>;
}

export function useI18n(): I18nContextValue {
  const ctx = useContext(I18nContext);
  if (!ctx) throw new Error('useI18n must be used inside I18nProvider');
  return ctx;
}
