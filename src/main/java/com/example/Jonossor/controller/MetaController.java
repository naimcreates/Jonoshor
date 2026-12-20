package com.example.Jonossor.controller;

import com.example.Jonossor.dto.MetaOption;
import com.example.Jonossor.dto.DistrictOption;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/meta")
public class MetaController {
    private static final List<DistrictOption> DISTRICTS = List.of(
            new DistrictOption("ঢাকা", "ঢাকা", "Dhaka"), new DistrictOption("গাজীপুর", "গাজীপুর", "Gazipur"),
            new DistrictOption("নারায়ণগঞ্জ", "নারায়ণগঞ্জ", "Narayanganj"), new DistrictOption("টাঙ্গাইল", "টাঙ্গাইল", "Tangail"),
            new DistrictOption("কিশোরগঞ্জ", "কিশোরগঞ্জ", "Kishoreganj"), new DistrictOption("মানিকগঞ্জ", "মানিকগঞ্জ", "Manikganj"),
            new DistrictOption("মুন্সীগঞ্জ", "মুন্সীগঞ্জ", "Munshiganj"), new DistrictOption("নরসিংদী", "নরসিংদী", "Narsingdi"),
            new DistrictOption("ফরিদপুর", "ফরিদপুর", "Faridpur"), new DistrictOption("গোপালগঞ্জ", "গোপালগঞ্জ", "Gopalganj"),
            new DistrictOption("মাদারীপুর", "মাদারীপুর", "Madaripur"), new DistrictOption("রাজবাড়ী", "রাজবাড়ী", "Rajbari"),
            new DistrictOption("শরীয়তপুর", "শরীয়তপুর", "Shariatpur"),
            new DistrictOption("চট্টগ্রাম", "চট্টগ্রাম", "Chattogram"), new DistrictOption("কক্সবাজার", "কক্সবাজার", "Cox's Bazar"),
            new DistrictOption("বান্দরবান", "বান্দরবান", "Bandarban"), new DistrictOption("রাঙামাটি", "রাঙামাটি", "Rangamati"),
            new DistrictOption("খাগড়াছড়ি", "খাগড়াছড়ি", "Khagrachhari"), new DistrictOption("ফেনী", "ফেনী", "Feni"),
            new DistrictOption("নোয়াখালী", "নোয়াখালী", "Noakhali"), new DistrictOption("লক্ষ্মীপুর", "লক্ষ্মীপুর", "Lakshmipur"),
            new DistrictOption("কুমিল্লা", "কুমিল্লা", "Cumilla"), new DistrictOption("চাঁদপুর", "চাঁদপুর", "Chandpur"),
            new DistrictOption("ব্রাহ্মণবাড়িয়া", "ব্রাহ্মণবাড়িয়া", "Brahmanbaria"),
            new DistrictOption("রাজশাহী", "রাজশাহী", "Rajshahi"), new DistrictOption("বগুড়া", "বগুড়া", "Bogura"),
            new DistrictOption("পাবনা", "পাবনা", "Pabna"), new DistrictOption("সিরাজগঞ্জ", "সিরাজগঞ্জ", "Sirajganj"),
            new DistrictOption("নাটোর", "নাটোর", "Natore"), new DistrictOption("নওগাঁ", "নওগাঁ", "Naogaon"),
            new DistrictOption("জয়পুরহাট", "জয়পুরহাট", "Joypurhat"), new DistrictOption("চাঁপাইনবাবগঞ্জ", "চাঁপাইনবাবগঞ্জ", "Chapainawabganj"),
            new DistrictOption("খুলনা", "খুলনা", "Khulna"), new DistrictOption("যশোর", "যশোর", "Jashore"),
            new DistrictOption("সাতক্ষীরা", "সাতক্ষীরা", "Satkhira"), new DistrictOption("বাগেরহাট", "বাগেরহাট", "Bagerhat"),
            new DistrictOption("চুয়াডাঙ্গা", "চুয়াডাঙ্গা", "Chuadanga"), new DistrictOption("ঝিনাইদহ", "ঝিনাইদহ", "Jhenaidah"),
            new DistrictOption("মাগুরা", "মাগুরা", "Magura"), new DistrictOption("নড়াইল", "নড়াইল", "Narail"),
            new DistrictOption("কুষ্টিয়া", "কুষ্টিয়া", "Kushtia"), new DistrictOption("মেহেরপুর", "মেহেরপুর", "Meherpur"),
            new DistrictOption("বরিশাল", "বরিশাল", "Barishal"), new DistrictOption("পটুয়াখালী", "পটুয়াখালী", "Patuakhali"),
            new DistrictOption("ভোলা", "ভোলা", "Bhola"), new DistrictOption("পিরোজপুর", "পিরোজপুর", "Pirojpur"),
            new DistrictOption("বরগুনা", "বরগুনা", "Barguna"), new DistrictOption("ঝালকাঠি", "ঝালকাঠি", "Jhalokati"),
            new DistrictOption("সিলেট", "সিলেট", "Sylhet"), new DistrictOption("মৌলভীবাজার", "মৌলভীবাজার", "Moulvibazar"),
            new DistrictOption("হবিগঞ্জ", "হবিগঞ্জ", "Habiganj"), new DistrictOption("সুনামগঞ্জ", "সুনামগঞ্জ", "Sunamganj"),
            new DistrictOption("রংপুর", "রংপুর", "Rangpur"), new DistrictOption("দিনাজপুর", "দিনাজপুর", "Dinajpur"),
            new DistrictOption("নীলফামারী", "নীলফামারী", "Nilphamari"), new DistrictOption("গাইবান্ধা", "গাইবান্ধা", "Gaibandha"),
            new DistrictOption("কুড়িগ্রাম", "কুড়িগ্রাম", "Kurigram"), new DistrictOption("লালমনিরহাট", "লালমনিরহাট", "Lalmonirhat"),
            new DistrictOption("ঠাকুরগাঁও", "ঠাকুরগাঁও", "Thakurgaon"), new DistrictOption("পঞ্চগড়", "পঞ্চগড়", "Panchagarh"),
            new DistrictOption("ময়মনসিংহ", "ময়মনসিংহ", "Mymensingh"), new DistrictOption("জামালপুর", "জামালপুর", "Jamalpur"),
            new DistrictOption("নেত্রকোনা", "নেত্রকোনা", "Netrokona"), new DistrictOption("শেরপুর", "শেরপুর", "Sherpur")
    );

    private static final List<MetaOption> ISSUE_TYPES = List.of(
            new MetaOption("CORRUPTION", "দুর্নীতি"),
            new MetaOption("CRIME", "অপরাধ"),
            new MetaOption("FAKE_NEWS", "ভুয়া খবর"),
            new MetaOption("PUBLIC_SERVICE", "জনসেবা")
    );

    @GetMapping("/districts")
    public List<DistrictOption> districts() { return DISTRICTS; }

    @GetMapping("/issue-types")
    public List<MetaOption> issueTypes() { return ISSUE_TYPES; }
}
