import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from matplotlib.patches import Rectangle
from pathlib import Path
# Original schematic using representative ranges discussed in the cited NASA/ESA sources.
# Bands intentionally share an altitude scale; thermodynamic landmarks are approximate.
for greek in [False,True]:
 fig=plt.figure(figsize=(8,10),dpi=200,facecolor='#090e1b')
 ax=fig.add_axes([.12,.18,.78,.62]);ax.set_facecolor('#090e1b');ax.set_xlim(0,10);ax.set_ylim(0,105)
 bands=[(0,45,'#634335','Deep CO₂ atmosphere','Βαθιά ατμόσφαιρα CO₂'),(45,50,'#c38d5a','Lower clouds','Κατώτερα νέφη'),(50,57,'#deb778','Middle clouds','Μεσαία νέφη'),(57,70,'#8596c0','Upper clouds','Ανώτερα νέφη'),(70,100,'#283957','Haze / mesosphere','Αχλύς / μεσόσφαιρα')]
 for lo,hi,col,en,el in bands:
  ax.add_patch(Rectangle((0,lo),5.6,hi-lo,facecolor=col,edgecolor='#090e1b',lw=1))
  txt=el if greek else en
  ax.text(.25,(lo+hi)/2,txt,color='#fff4df' if lo<45 or lo>=70 else '#101725',va='center',fontsize=12,fontweight='bold')
 # Surface symbol; clouds are bands, not an instantaneous profile.
 ax.plot([0,5.6],[0,0],color='#efad71',lw=5)
 landmarks=[(0,'≈465 °C · 92 bar'),(50,'≈30–70 °C · 1 bar'),(70,'≈−45 °C · 0.04 bar')]
 for y,label in landmarks:
  ax.plot([5.7,6.1],[y,y],color='#b7c7df',lw=1)
  ax.text(6.2,y,label,color='#e7eaf2',va='center',fontsize=10)
 # Broad wavelength sensitivity brackets; label offset avoids narrow-layer crowding.
 ax.annotate('UV\n≈65–70 km',xy=(5.4,67.5),xytext=(7.1,86),color='#b8c8f1',fontsize=12,ha='center',arrowprops=dict(arrowstyle='->',color='#b8c8f1',lw=1.5))
 ax.annotate(('Ημερήσιο NIR\n≈50–60 km\nΑσυνέχεια νεφών' if greek else 'Dayside NIR\n≈50–60 km\nCloud discontinuity'),xy=(5.4,54),xytext=(7.5,26),color='#f3cc8d',fontsize=12,ha='center',arrowprops=dict(arrowstyle='->',color='#f3cc8d',lw=1.5))
 ax.set_xticks([]);ax.set_yticks([0,20,40,50,60,70,80,100]);ax.tick_params(colors='#b7c7df',labelsize=11)
 ax.set_ylabel('Ύψος πάνω από την επιφάνεια (km)' if greek else 'Altitude above the surface (km)',color='#b7c7df',fontsize=12)
 for side in ['top','right','bottom']:ax.spines[side].set_visible(False)
 ax.spines['left'].set_color('#5b6b85')
 fig.text(.10,.94,'ΑΤΜΟΣΦΑΙΡΑ ΤΗΣ ΑΦΡΟΔΙΤΗΣ' if greek else 'VENUS ATMOSPHERE',color='#f3cc8d',fontsize=19,weight='bold')
 fig.text(.10,.895,'Από την επιφάνεια ως τις κορυφές των νεφών' if greek else 'From the surface to the cloud tops',color='#e7eaf2',fontsize=13)
 fig.text(.10,.852,'Ενδεικτική δομή • κοινή κλίμακα ύψους' if greek else 'Representative structure • shared altitude scale',color='#91b7ed',fontsize=11)
 foot=('Προσεγγιστικά όρια: εξαρτώνται από πλάτος και κατάσταση νεφών.\nΤα μήκη κύματος δειγματοληπτούν ευρείες, επικαλυπτόμενες περιοχές.\nΟι τιμές δεν είναι πρόγνωση ή ζωντανή ατμοσφαιρική μέτρηση.' if greek else 'Approximate boundaries vary with latitude and cloud state.\nWavelengths sample broad, overlapping altitude regions.\nValues are not a forecast or a live atmospheric measurement.')
 fig.text(.10,.095,foot,color='#adbdd5',fontsize=10,linespacing=1.6)
 fig.text(.10,.025,'VenusEvents • Original diagram / Πρωτότυπο διάγραμμα\nSources: NASA Venus Facts; NASA/CR-20240000076; ESA Venus Express',color='#8090aa',fontsize=8)
 fig.savefig((Path(__file__).resolve().parents[1] / 'app/src/main/assets')/('atmosphere-el.png' if greek else 'atmosphere-en.png'),facecolor=fig.get_facecolor())
 plt.close(fig)
