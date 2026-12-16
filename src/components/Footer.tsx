import React from 'react';
import { Link } from 'react-router-dom';

const Footer: React.FC = () => {

  return (
    <footer className="relative bg-transparent text-white py-12">
      <div className="max-w-7xl mx-auto px-4">
        <div className="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-6 gap-8 mb-12">
          <div className="col-span-2">
            <Link className="flex items-center mb-6 text-left" to="/" aria-label="Praise FM USA home">
              <img
                src="https://res.cloudinary.com/dtecypmsh/image/upload/v1769820657/logo_hochsa.webp"
                alt="Praise FM USA Logo"
                className="h-10 w-auto object-contain"
                style={{ filter: 'invert(1) hue-rotate(180deg)' }}
              />
            </Link>
            <p className="text-slate-300 text-sm leading-relaxed max-w-sm font-normal">
              Your home for the world's best worship music, exclusive devotional content, and the next generation of faith-filled artists. Curated daily for your spirit.
            </p>
          </div>
          <div>
            <h4 className="font-semibold uppercase text-[11px] tracking-widest mb-6 text-white/75">Music</h4>
            <ul className="space-y-4 text-sm font-normal text-slate-300">
              <li><Link to="/music" className="hover:text-[#ff6600] transition-colors text-left">Praise FM Playlist</Link></li>
              <li><Link to="/new-releases" className="hover:text-[#ff6600] transition-colors text-left">New Releases</Link></li>
              <li><Link to="/artists" className="hover:text-[#ff6600] transition-colors text-left">Featured Artists</Link></li>
            </ul>
          </div>
          <div>
            <h4 className="font-semibold uppercase text-[11px] tracking-widest mb-6 text-white/75">Radio</h4>
            <ul className="space-y-4 text-sm font-normal text-slate-300">
              <li><Link to="/schedule" className="hover:text-[#ff6600] transition-colors text-left">Full Schedule</Link></li>
              <li><Link to="/presenters" className="hover:text-[#ff6600] transition-colors text-left">Our Presenters</Link></li>
              <li><Link to="/sermons" className="hover:text-[#ff6600] transition-colors text-left">Sermons</Link></li>
            </ul>
          </div>
          <div>
            <h4 className="font-semibold uppercase text-[11px] tracking-widest mb-6 text-white/75">Support</h4>
            <ul className="space-y-4 text-sm font-normal text-slate-300">
              <li><Link to="/help" className="hover:text-[#ff6600] transition-colors text-left">Help Center</Link></li>
              <li><Link to="/feedback" className="hover:text-[#ff6600] transition-colors text-left">Feedback &amp; Support</Link></li>
              <li><a href="mailto:fmpraiseradio@gmail.com" className="hover:text-[#ff6600] transition-colors">Direct Contact</a></li>
            </ul>
          </div>
          <div>
            <h4 className="font-semibold uppercase text-[11px] tracking-widest mb-6 text-white/75">Follow Us</h4>
            <ul className="space-y-4 text-sm font-normal text-slate-300">
              <li><a href="https://www.instagram.com/fmpraise.usa/" target="_blank" rel="noopener noreferrer" className="hover:text-[#ff6600] transition-colors">Instagram</a></li>
            </ul>
          </div>
        </div>
        <div className="border-t border-white/15 pt-8 flex flex-col md:flex-row justify-between items-center gap-4 text-[10px] font-normal text-slate-400 uppercase tracking-widest">
          <p>© 2026 PRAISE FM USA. INSPIRED BY EXCELLENCE.</p>
          <div className="flex flex-wrap justify-center gap-x-6 gap-y-3">
            <Link to="/privacy" className="hover:text-white transition-colors">Privacy Policy</Link>
            <Link to="/terms" className="hover:text-white transition-colors">Terms of Use</Link>
            <Link to="/cookies" className="hover:text-white transition-colors">Cookies</Link>
          </div>
        </div>
      </div>
    </footer>
  );
};

export default Footer;
